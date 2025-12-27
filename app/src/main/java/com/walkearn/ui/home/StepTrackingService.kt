package com.walkearn.ui.home

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.walkearn.R
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class StepTrackingService : Service(), SensorEventListener {

    private val TAG = "StepTrackingService"

    private var sensorManager: SensorManager? = null
    private var stepSensor: Sensor? = null

    private var baseSteps = -1
    private var sessionSteps = 0
    private var lastSavedDate = getCurrentDate()
    private var isSessionActive = false

    private var stepUpdateCallback: ((Float) -> Unit)? = null
    private var apiCallback: (() -> Unit)? = null

    private val binder = LocalBinder()

    private var currentSessionSteps = 0
    private var baseStepsFromAPI = 0
    private var sessionStepLimit = 200
    private var initialSensorCount: Int = -1


    inner class LocalBinder : Binder() {
        fun getService(): StepTrackingService = this@StepTrackingService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundServiceNotification()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startForegroundServiceNotification() {
        val channelId = "step_tracking_channel"
        val channelName = "Step Tracking"
        val channel =
            NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_LOW)
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)

        val notification: Notification =
            NotificationCompat.Builder(this, channelId).setContentTitle("Step Tracking Active")
                .setContentText("Striderace is counting your steps...")
                .setSmallIcon(R.drawable.ic_center_foot_step).build()

        startForeground(1, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "Service started")
        return START_STICKY
    }

   /* fun startSession(): Boolean {
        if (isSessionActive) return false
        Log.d(TAG, "Starting new step session")

        // Reset baseline and counters
        baseSteps = -1
        sessionSteps = 0
        lastSavedDate = getCurrentDate()

        registerSensor()
        isSessionActive = true

        return true
    }
*/

    fun startSession(baseSteps: Int = 0, dailyLimit: Int = 200): Boolean {
        baseStepsFromAPI = baseSteps
        sessionStepLimit = dailyLimit
        currentSessionSteps = 0
        initialSensorCount = -1 // reset baseline
        isSessionActive = true

        registerSensor()
        return true
    }



    fun stopSession() {
        /*Log.d(TAG, "Stopping step session")
        isSessionActive = false
        unregisterSensor()*/
        if (!isSessionActive) return

        isSessionActive = false
        unregisterSensor() // or stop step counting logic
        stopForeground(true)
        stopSelf()

        // ✅ Trigger API sync callback when session stops
        apiCallback?.invoke()

        Log.d(TAG, "Session stopped and API callback invoked")
    }

    fun isSessionActive(): Boolean = isSessionActive

    fun setStepUpdateCallback(callback: (Float) -> Unit) {
        this.stepUpdateCallback = callback
    }

    fun setApiCallback(callback: () -> Unit) {
        this.apiCallback = callback
    }

    /*override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return

        val totalSteps = event.values[0].toInt()

        // Reset if day changed
        val currentDate = getCurrentDate()
        if (currentDate != lastSavedDate) {
            baseSteps = -1
            sessionSteps = 0
            lastSavedDate = currentDate
            Log.d(TAG, "New day detected — resetting baseline")
        }

        // Initialize baseline on first reading
        if (baseSteps == -1) {
            baseSteps = totalSteps
            Log.d(TAG, "Baseline step count set to $baseSteps")
        }

        // Calculate steps relative to baseline
        sessionSteps = totalSteps - baseSteps
        if (sessionSteps < 0) sessionSteps = 0

        Log.d(TAG, "Total steps: $totalSteps, Session steps: $sessionSteps")

        // Send updates to fragment
        stepUpdateCallback?.invoke(sessionSteps.toFloat())

        // Example API trigger every 200 steps (you can modify)
        if (sessionSteps % 150 == 0 && sessionSteps > 0) {
            apiCallback?.invoke()
        }
    }*/
    override fun onSensorChanged(event: SensorEvent?) {
        if (!isSessionActive) return
        val stepCount = event?.values?.get(0)?.toInt() ?: return

        // Initialize base sensor count on first event
        if (initialSensorCount == -1) {
            initialSensorCount = stepCount
        }

        // Calculate session delta
        currentSessionSteps = stepCount - initialSensorCount

        val totalStepsToday = baseStepsFromAPI + currentSessionSteps

        if (totalStepsToday >= sessionStepLimit) {
            currentSessionSteps = sessionStepLimit - baseStepsFromAPI  // clamp
            stepUpdateCallback?.invoke(currentSessionSteps.toFloat())
            stopSession()  // triggers API sync
            return
        }

        stepUpdateCallback?.invoke(currentSessionSteps.toFloat())
    }



    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun registerSensor() {
        stepSensor?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            Log.d(TAG, "Step sensor registered")
        } ?: Log.e(TAG, "Step sensor not available on device")
    }

    private fun unregisterSensor() {
        sensorManager?.unregisterListener(this)
        Log.d(TAG, "Step sensor unregistered")
    }

    fun getCurrentStepCount(): Int {
        return sessionSteps
    }


    override fun onDestroy() {
        super.onDestroy()
        unregisterSensor()
        Log.d(TAG, "Service destroyed")
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}