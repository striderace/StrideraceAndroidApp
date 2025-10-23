package com.walkearn.ui.home

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.fitness.Fitness
import com.google.android.gms.fitness.FitnessOptions
import com.google.android.gms.fitness.data.DataType
import com.google.android.gms.fitness.data.Field
import com.google.android.gms.fitness.request.OnDataPointListener
import com.google.android.gms.fitness.request.SensorRequest
import com.walkearn.R
import com.walkearn.core.Session
import com.walkearn.data.pojo.request.AddStepRequest
import com.walkearn.data.repository.UserRepository
import com.walkearn.ui.activity.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@AndroidEntryPoint
class StepTrackingServiceBackup : Service() {

    private val TAG = "StepTrackingService"
    private val NOTIFICATION_ID = 1001
    private val CHANNEL_ID = "step_tracking_channel"

    private val binder = LocalBinder()

    // Google Fit related
    private var fitnessOptions: FitnessOptions? = null
    private var googleAccount: GoogleSignInAccount? = null
    private var sensorListener: OnDataPointListener? = null
    private var sensorRegistered = false

    // Step tracking variables
    private var sessionActive = false
    private var sessionStepsWhenStarted = 0f // Steps already completed when session started
    private var totalStepsFromSensors = 0f // Cumulative steps from sensors during this session
    private val sessionStepLimit = 200f

    // Handler for smooth UI updates
    private val handler = Handler(Looper.getMainLooper())
    private var isUpdating = false
    private val UPDATE_INTERVAL_MS = 200L

    // Callbacks
    private var stepUpdateCallback: ((Float) -> Unit)? = null
    private var apiCallback: (() -> Unit)? = null

    // Session management
    @Inject
    lateinit var session: Session

    @Inject
    lateinit var userRepository: UserRepository

    // SharedPreferences for persistence
    private lateinit var sharedPrefs: SharedPreferences

    private fun callAddStepToAPI() {
        if (session.sessionStepCount <= 0) {
            Log.d(TAG, "No steps to sync")
            return
        }

        val stepsToSync = if (session.totalStepCountFromAPI > 0) {
            val newSteps = session.sessionStepCount.toInt() - session.totalStepCountFromAPI
            maxOf(0, newSteps)
        } else {
            session.sessionStepCount.toInt()
        }

        if (stepsToSync > 0) {
            Log.d(TAG, "Syncing $stepsToSync steps to API")
            CoroutineScope(Dispatchers.Main).launch {
                userRepository.addSteps(AddStepRequest(total_step = stepsToSync.toString()))
            }
        } else {
            Log.d(TAG, "No new steps to sync")
        }
    }

    inner class LocalBinder : Binder() {
        fun getService(): StepTrackingServiceBackup = this@StepTrackingServiceBackup
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        createNotificationChannel()

        sharedPrefs = getSharedPreferences("step_tracking_prefs", MODE_PRIVATE)
        restoreSessionState()
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.d(TAG, "Service bound")
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service started")
        startForeground(NOTIFICATION_ID, createNotification())
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service destroyed")
        //cleanup()
    }

    fun setStepUpdateCallback(callback: (Float) -> Unit) {
        this.stepUpdateCallback = callback
    }

    fun setApiCallback(callback: () -> Unit) {
        this.apiCallback = callback
    }

    fun initializeFitness(fitnessOptions: FitnessOptions, googleAccount: GoogleSignInAccount) {
        this.fitnessOptions = fitnessOptions
        this.googleAccount = googleAccount
        Log.d(TAG, "Fitness initialized")

        // If session was active before, resume it
        if (sessionActive) {
            subscribeToRealTimeUpdates()
        }
    }

    private var sessionStartTime = 0L

    fun isReadyToStart(): Boolean {
        return fitnessOptions != null && googleAccount != null
    }

    // Modified startSession in Service
    fun startSession(): Boolean {
        if (!isReadyToStart()) {
            Log.w(TAG, "Service not ready to start session - fitness not initialized")
            return false
        }

        if (session.sessionStepCount >= sessionStepLimit) {
            Log.d(TAG, "Session limit already reached")
            apiCallback?.invoke()
            return false
        }

        sessionActive = true
        session.lastSessionDate = getCurrentDate()
        sessionStepsWhenStarted = session.sessionStepCount
        totalStepsFromSensors = 0f

        Log.d(TAG, "Session started - Previous steps: $sessionStepsWhenStarted")

        saveSessionState()
        subscribeToRealTimeUpdates()
        startUpdating()
        updateNotification()
        sessionStartTime = System.currentTimeMillis()

        return true
    }


    fun stopSession() {
        sessionActive = false
        session.lastSessionDate = getCurrentDate()

        stopUpdating()
        unsubscribeFromRealTimeUpdates()
        saveSessionState()
        updateNotification()

        Log.d(TAG, "Session stopped with ${session.sessionStepCount} total steps")

        // Stop service after a short delay to ensure state is saved
        handler.postDelayed({
            stopSelf()
        }, 1000)
    }

    fun isSessionActive(): Boolean = sessionActive

    private fun subscribeToRealTimeUpdates() {
        if (sensorRegistered || fitnessOptions == null || googleAccount == null) {
            Log.d(TAG, "Cannot subscribe - sensor already registered or missing dependencies")
            return
        }

        try {
            Log.d(TAG, "Subscribing to real-time step updates...")

            sensorListener = OnDataPointListener { dataPoint ->
                if (sessionActive) {
                    val dataPointTime = dataPoint.getTimestamp(TimeUnit.MILLISECONDS)
                    if (dataPointTime >= sessionStartTime) {
                        val stepDelta = dataPoint.getValue(Field.FIELD_STEPS).asInt()
                        if (stepDelta > 0) {
                            synchronized(this) {
                                totalStepsFromSensors += stepDelta.toFloat()
                                Log.d(TAG, "Step delta: $stepDelta, Total from sensors: $totalStepsFromSensors")
                            }
                        }
                    }
                }
            }

            Fitness.getSensorsClient(this, googleAccount!!)
                .add(
                    SensorRequest.Builder()
                        .setDataType(DataType.TYPE_STEP_COUNT_DELTA)
                        .setSamplingRate(1, TimeUnit.SECONDS)
                        .setFastestRate(500, TimeUnit.MILLISECONDS)
                        .setAccuracyMode(SensorRequest.ACCURACY_MODE_HIGH)
                        .build(),
                    sensorListener!!
                )
                .addOnSuccessListener {
                    sensorRegistered = true
                    Log.d(TAG, "Sensor registered successfully")
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Failed to register sensor: ${exception.message}", exception)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error in subscribeToRealTimeUpdates: ${e.message}", e)
        }
    }

    private fun unsubscribeFromRealTimeUpdates() {
        if (!sensorRegistered || sensorListener == null || googleAccount == null) return

        try {
            Fitness.getSensorsClient(this, googleAccount!!)
                .remove(sensorListener!!)
                .addOnSuccessListener {
                    sensorRegistered = false
                    sensorListener = null
                    Log.d(TAG, "Sensor listener removed successfully")
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Failed to remove sensor listener: ${exception.message}")
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error removing sensor listener: ${e.message}")
        }
    }

    private fun startUpdating() {
        if (isUpdating) return
        isUpdating = true
        handler.post(updateRunnable)
    }

    private fun stopUpdating() {
        isUpdating = false
        handler.removeCallbacks(updateRunnable)
    }

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (!sessionActive) {
                stopUpdating()
                return
            }

            synchronized(this@StepTrackingServiceBackup) {
                if (totalStepsFromSensors > 0) {
                    // Calculate new total: steps before session + new steps from sensors
                    val newTotalSteps = sessionStepsWhenStarted + totalStepsFromSensors
                    val cappedSteps = newTotalSteps.coerceAtMost(sessionStepLimit)

                    // Only update if there's a meaningful change
                    if (cappedSteps != session.sessionStepCount) {
                        session.sessionStepCount = cappedSteps
                        session.lastSessionDate = getCurrentDate()

                        Log.d(TAG, "Updated steps: ${session.sessionStepCount} (base: $sessionStepsWhenStarted + sensors: $totalStepsFromSensors)")
                        if (session.sessionStepCount >= sessionStepLimit) {
                           callAddStepToAPI()
                        }

                        stepUpdateCallback?.invoke(session.sessionStepCount)

                        if (session.sessionStepCount >= sessionStepLimit) {
                            sessionActive = false
                            saveSessionState()
                            updateNotification()
                            apiCallback?.invoke()
                            stopUpdating()
                            return
                        }

                        saveSessionState()
                        updateNotification()
                    }
                }
            }

            if (isUpdating) {
                handler.postDelayed(this, UPDATE_INTERVAL_MS)
            }
        }
    }

    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Step Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows step counting progress"
                setShowBadge(false)
                setSound(null, null)
            }

            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    // Add this method to your StepTrackingService class
    fun getCurrentStepCount(): Float {
        return session.sessionStepCount
    }

    private fun createNotification(): Notification {
        val intent = Intent(this, HomeActivity::class.java).apply {
            //Intent.setFlags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val currentSteps = session.sessionStepCount.toInt()
        val remainingSteps = (sessionStepLimit - session.sessionStepCount).toInt()

        val title = if (sessionActive) {
            "Step Counter Active"
        } else {
            "Step Counter Paused"
        }

        val text = when {
            session.sessionStepCount >= sessionStepLimit -> "Daily goal completed! (200/200 steps)"
            sessionActive -> "Steps: $currentSteps/200 • $remainingSteps remaining"
            session.sessionStepCount > 0 -> "Paused at $currentSteps steps"
            else -> "Tap to start counting steps"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.image_app_logo)
            .setContentIntent(pendingIntent)
            .setOngoing(sessionActive)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }

    private fun updateNotification() {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification())
    }

    private fun cleanup() {
        stopUpdating()
        unsubscribeFromRealTimeUpdates()
        stepUpdateCallback = null
        apiCallback = null
    }

    private fun saveSessionState() {
        sharedPrefs.edit().apply {
            putBoolean("session_active", sessionActive)
            putFloat("session_step_count", session.sessionStepCount)
            putString("last_session_date", session.lastSessionDate)
            putFloat("session_steps_when_started", sessionStepsWhenStarted)
            putFloat("total_steps_from_sensors", totalStepsFromSensors)
            apply()
        }
        Log.d(TAG, "Session state saved: active=$sessionActive, steps=${session.sessionStepCount}")
    }

    private fun restoreSessionState() {
        val savedDate = sharedPrefs.getString("last_session_date", "")
        val currentDate = getCurrentDate()
        Log.d(TAG,"Saved Date: $savedDate & Current Date: $currentDate")

        sessionActive = sharedPrefs.getBoolean("session_active", false)
        val savedSteps = sharedPrefs.getFloat("session_step_count", 0f)
        sessionStepsWhenStarted = sharedPrefs.getFloat("session_steps_when_started", 0f)
        totalStepsFromSensors = sharedPrefs.getFloat("total_steps_from_sensors", 0f)

        if (session.sessionStepCount.toInt() <= 0) {
            sessionActive = false
            session.sessionStepCount = 0f
            session.lastSessionDate = currentDate
            sessionStepsWhenStarted = 0f
            totalStepsFromSensors = 0f

        }

        /*if (savedSteps > 0) {
            session.sessionStepCount = savedSteps
            //session.lastSessionDate = savedDate
        }*/

        /*if (savedDate == currentDate) {
            // Same day - restore saved state
            sessionActive = sharedPrefs.getBoolean("session_active", false)
            val savedSteps = sharedPrefs.getFloat("session_step_count", 0f)
            sessionStepsWhenStarted = sharedPrefs.getFloat("session_steps_when_started", 0f)
            totalStepsFromSensors = sharedPrefs.getFloat("total_steps_from_sensors", 0f)

            if (savedSteps > 0) {
                session.sessionStepCount = savedSteps
                session.lastSessionDate = savedDate
            }

            Log.d(TAG, "Session state restored: active=$sessionActive, steps=${session.sessionStepCount}")
        } else {
            // New day - reset everything
            sessionActive = false
            session.sessionStepCount = 0f
            session.lastSessionDate = currentDate
            sessionStepsWhenStarted = 0f
            totalStepsFromSensors = 0f

            // Clear old preferences for new day
            sharedPrefs.edit().clear().apply()
            saveSessionState()

            Log.d(TAG, "New day detected - session reset")
        }*/
    }
}