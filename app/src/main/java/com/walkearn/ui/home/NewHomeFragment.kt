package com.walkearn.ui.home

import CommonUtils
import PermissionManager
import Permissions
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.fitness.Fitness
import com.google.android.gms.fitness.FitnessOptions
import com.google.android.gms.fitness.data.*
import com.google.android.gms.fitness.request.OnDataPointListener
import com.google.android.gms.fitness.request.SensorRequest
import com.google.android.gms.fitness.result.DataReadResponse
import com.google.android.gms.tasks.OnSuccessListener
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.FitnessDataResponseModel
import com.walkearn.data.pojo.request.AddStepRequest
import com.walkearn.databinding.HomeFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.SubscriptionFragment
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.annotation.Nullable
import kotlin.math.abs

// Key improvements for smoother step updates

@AndroidEntryPoint
class NewHomeFragment : BaseFragment<HomeFragmentBinding>(), PermissionManager.PermissionListener, OnSuccessListener<Any> {

    private val loginViewModel: LoginViewModel by viewModels()

    private val TAG = "HomeFragment"
    private var fitnessOptions: FitnessOptions? = null
    private var fitnessDataResponseModel: FitnessDataResponseModel? = null
    private var historyStepCount = 0f
    private var realtimeStepCount = 0f
    private var lastDisplayedTotal = 0f
    private var sensorRegistered = false
    private var baselineSteps = 0f
    private var currentDate: String = ""

    private val handler = Handler(Looper.getMainLooper())
    private var isHandlerRunning = false

    // Improved step tracking variables
    private var totalPendingSteps = 0f
    private var lastProcessedSteps = 0f
    private var currentlyAnimating = false
    private var stepAnimator: ValueAnimator? = null

    private var sensorListener: OnDataPointListener? = null
    private var sessionActive = false
    private val sessionStepLimit = 200f

    private val UPDATE_INTERVAL_MS = 100L // Balanced update interval
    private var totalBalance: Float? = null

    // Google Fit permission request code
    private val GOOGLE_FIT_PERMISSIONS_REQUEST_CODE = 1

    private val withDrawSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.extras?.getString("withDrawSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    private fun callGetUserDetailsAPI() {
        loginViewModel.getUserDetails()
    }

    private fun callGetTotalStepEarnAPI() {
        loginViewModel.getTotalStepEarn()
    }

    private fun observeLiveData() {
        loginViewModel.getUserDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        session.user = it
                        session.userSession = it.token.toString()
                        binding.textViewUserGreetings.text =
                            String.format("Hello! %s", it.fullname?.split(" ")?.get(0) ?: "")
                        TextDecorator.decorate(
                            binding.textViewUserGreetings, binding.textViewUserGreetings.text.toString()
                        ).setTextColor(
                            R.color.white, "Hello!"
                        ).setTypeface(
                            getFont(R.font.golos_regular, requireContext()), "Hello!"
                        ).build()
                        binding.imageViewUserIcon.loadImageFromServerAny(it.profileImage)
                        callGetTotalStepEarnAPI()
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })

        loginViewModel.getTotalStepEarnLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                        binding.textViewTotalBalance.text =
                            String.format("%s", "${it.earning}\nTotal Balance")

                        binding.textViewTotalSteps.text =
                            String.format("%s", "${it.totalStep}\nTotal Steps")
                        session.totalStepCountFromAPI = it.totalStep?.toInt()?:0
                        setTextDecoration()

                        totalBalance = it.earning?.toFloat()
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })

        loginViewModel.addStepsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    callGetTotalStepEarnAPI()
                }
                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }

    override fun createViewBinding(inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(inflater, container, attachToRoot)
    }

    override fun bindData() {
        fitnessDataResponseModel = FitnessDataResponseModel()
        setUpData()
        setTextDecoration()
        currentDate = getCurrentDate()
        checkAndResetDailySession()
        setClickListener()
        updateStepCountUI()

        // Delay permission check to ensure UI is ready
        handler.postDelayed({
            checkPermissions()
        }, 300)
    }

    private fun setUpData() = with(binding) {
        val currentSteps = session.sessionStepCount.toInt()
        textViewTotalSteps.text = String.format("%d\nTotal Steps", currentSteps)
        textViewLevel.text = String.format("%s", "Bronze Level")
        roundSeekBar.progress = currentSteps.toLong()
        lastDisplayedTotal = currentSteps.toFloat()
    }

    private fun setTextDecoration() = with(binding) {


        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Steps"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Total Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Steps"
        ).build()

        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Balance"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Total Balance"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Balance"
        ).build()
    }

    override fun setUpToolbar() {}

    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    private fun checkAndResetDailySession() {
        val lastSessionDate = session.lastSessionDate ?: ""
        val today = getCurrentDate()

        if (lastSessionDate != today) {
            session.sessionStepCount = 0f
            session.lastSessionDate = today
            Log.d(TAG, "New day detected. Session steps reset.")
        }
    }

    private fun checkPermissions() {
        if (!PermissionManager.hasPermissions(requireContext(), *Permissions.LOCATION_PERMISSION)) {
            PermissionManager.requestPermissions(
                this, this, "", *Permissions.LOCATION_PERMISSION
            )
        } else {
            checkGoogleFitPermission()
        }
    }

    private fun checkGoogleFitPermission() {
        fitnessOptions = FitnessOptions.builder()
            .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ).build()

        try {
            val account: GoogleSignInAccount = getGoogleAccount()

            if (!GoogleSignIn.hasPermissions(account, fitnessOptions!!)) {
                GoogleSignIn.requestPermissions(
                    this, GOOGLE_FIT_PERMISSIONS_REQUEST_CODE, account, fitnessOptions!!
                )
            } else {
                getTodayStepHistory()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking Google Fit permissions: ${e.message}")
            // Show error message to user
            Toast.makeText(
                requireContext(),
                "Error connecting to Google Fit. Please try again.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun getGoogleAccount(): GoogleSignInAccount {
        return GoogleSignIn.getAccountForExtension(requireContext(), fitnessOptions!!)
    }

    // Handle Google Fit permission result
    override fun onActivityResult(
        requestCode: Int, resultCode: Int, @Nullable data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            Log.d(TAG, "Google Fit permissions granted, starting data reading")
            getTodayStepHistory()
        } else {
            Log.e(TAG, "Google Fit permission not granted, resultCode: $resultCode")
            Toast.makeText(
                requireContext(),
                "Google Fit permissions required for step tracking",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        PermissionManager.onRequestPermissionsResult(
            this, this, requestCode, permissions, grantResults
        )
    }
    private fun getTodayStepHistory() {
        try {
            val startTime = getStartOfDay()
            val endTime = System.currentTimeMillis()

            Log.d(TAG, "Reading step history from $startTime to $endTime")

            val readRequest = com.google.android.gms.fitness.request.DataReadRequest.Builder()
                .aggregate(DataType.TYPE_STEP_COUNT_DELTA, DataType.AGGREGATE_STEP_COUNT_DELTA)
                .bucketByTime(1, TimeUnit.DAYS)
                .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
                .build()

            Fitness.getHistoryClient(requireActivity(), getGoogleAccount()).readData(readRequest)
                .addOnSuccessListener { response ->
                    var totalSteps = 0f
                    for (bucket in response.buckets) {
                        val stepsDataSet = bucket.getDataSet(DataType.AGGREGATE_STEP_COUNT_DELTA)
                        for (dataPoint in stepsDataSet?.dataPoints!!) {
                            totalSteps += dataPoint.getValue(Field.FIELD_STEPS).asInt()
                        }
                    }
                    historyStepCount = totalSteps
                    Log.d(TAG, "Retrieved step history: $historyStepCount")
                    subscribeToRealTimeUpdates()
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Failed to load step history: ${exception.localizedMessage}", exception)
                    historyStepCount = 0f
                    subscribeToRealTimeUpdates()
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error in getTodayStepHistory: ${e.message}", e)
            subscribeToRealTimeUpdates()
        }
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun subscribeToRealTimeUpdates() {
        if (sensorRegistered) return

        try {
            Log.d(TAG, "Subscribing to real-time step updates...")

            sensorListener = OnDataPointListener { dataPoint ->
                if (sessionActive) {
                    val stepDelta = dataPoint.getValue(Field.FIELD_STEPS).asInt()
                    if (stepDelta > 0) {
                        synchronized(this) {
                            totalPendingSteps += stepDelta.toFloat()
                        }
                        Log.d(TAG, "Step delta received: $stepDelta, Total pending: $totalPendingSteps")
                    }
                }
            }

            Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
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
                    Log.e(TAG, "Failed to register sensor: ${exception.localizedMessage}", exception)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Error in subscribeToRealTimeUpdates: ${e.message}", e)
        }
    }

    private fun startHandler() {
        if (isHandlerRunning) return
        isHandlerRunning = true
        handler.postDelayed(updateRunnable, UPDATE_INTERVAL_MS)
    }

    private fun stopHandler() {
        isHandlerRunning = false
        handler.removeCallbacks(updateRunnable)
    }

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (!sessionActive || !isAdded || isDetached) {
                stopHandler()
                return
            }

            synchronized(this@NewHomeFragment) {
                if (totalPendingSteps > 0) {
                    val availableSteps = sessionStepLimit - session.sessionStepCount
                    val stepsToAdd = minOf(totalPendingSteps, availableSteps, 1f) // Add max 1 step at a time for smoothness

                    if (stepsToAdd > 0) {
                        session.sessionStepCount += stepsToAdd
                        session.sessionStepCount = session.sessionStepCount.coerceAtMost(sessionStepLimit)
                        session.lastSessionDate = getCurrentDate()

                        totalPendingSteps -= stepsToAdd

                        Log.d(TAG, "Added steps: $stepsToAdd, Session total: ${session.sessionStepCount}")

                        if (session.sessionStepCount >= sessionStepLimit) {
                            sessionActive = false
                            binding.imageViewPlayPause.isSelected = false
                            handler.post {
                                Toast.makeText(requireContext(), "Congratulations! You reached 200 steps!", Toast.LENGTH_LONG).show()
                            }
                            callAddStepToAPI()
                        }

                        updateStepCountUISmooth()
                    }
                }
            }

            if (isHandlerRunning) {
                handler.postDelayed(this, UPDATE_INTERVAL_MS)
            }
        }
    }

    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            if (!sessionActive) {
                startSession()
            } else {
                stopSession()
            }
        }

        imageViewNotification.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, NotificationFragment::class.java)
                .start()
        }

        layoutLevel.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, SubscriptionFragment::class.java)
                .addBundle(
                    SubscriptionFragment.createBundle(
                        isFromSignUp = false
                    )
                ).start()
        }

        layoutRules.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, RulesFragment::class.java).start()
        }

        layoutTotalBalance.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, WalletFragment::class.java)
                .addBundle(
                    WalletFragment.createBundle(
                        totalEarnedCoin = totalBalance ?: 0F,
                        totalAvailableCoin = session.user?.earning ?: 0F,
                        totalWithdrawCoin = 0F
                    )
                ).forResult(withDrawSuccessResult).start()
        }

        layoutReferEarn.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, ReferAndEarnFragment::class.java)
                .start()
        }

        imageViewUserIcon.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, ProfileFragment::class.java)
                .start()
        }
    }

    private fun startSession() {
        if (session.sessionStepCount >= sessionStepLimit) {
            //Toast.makeText(requireContext(), "Daily step limit of 200 reached!", Toast.LENGTH_SHORT).show()
            callAddStepToAPI()
            return
        }

        sessionActive = true
        binding.imageViewPlayPause.isSelected = true

        // Reset pending steps when starting new session
        synchronized(this) {
            totalPendingSteps = 0f
            lastProcessedSteps = session.sessionStepCount
        }

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readDailyTotal(DataType.TYPE_STEP_COUNT_CUMULATIVE)
            .addOnSuccessListener { dataSet ->
                val totalSteps = dataSet.dataPoints.firstOrNull()?.getValue(Field.FIELD_STEPS)?.asInt()?.toFloat() ?: 0f
                baselineSteps = totalSteps
                Toast.makeText(requireContext(), "Step counting started!", Toast.LENGTH_SHORT).show()
                Log.d(TAG, "Session started with baseline: $baselineSteps")
            }
            .addOnFailureListener { exception ->
                baselineSteps = historyStepCount + realtimeStepCount
                Toast.makeText(requireContext(), "Step counting started!", Toast.LENGTH_SHORT).show()
                Log.e(TAG, "Failed to get baseline steps: ${exception.message}")
            }

        startHandler()
    }

    private fun stopSession() {
        sessionActive = false
        binding.imageViewPlayPause.isSelected = false
        session.lastSessionDate = getCurrentDate()
        stopHandler()

        //Toast.makeText(requireContext(), "Step counting stopped. Steps saved: ${session.sessionStepCount.toInt()}", Toast.LENGTH_SHORT).show()
        updateStepCountUI()
        callAddStepToAPI()
    }

    private fun callAddStepToAPI() {
        if (session.totalStepCountFromAPI != 0){
            val newSteps = session.sessionStepCount.toInt().minus(session.totalStepCountFromAPI)
            loginViewModel.addSteps(AddStepRequest(total_step = newSteps.toString()))
        }else{
            loginViewModel.addSteps(AddStepRequest(total_step = session.sessionStepCount.toInt().toString()))
        }
    }

    private fun updateStepCountUISmooth() {
        if (!isAdded || isDetached) return

        val displaySteps = session.sessionStepCount.coerceAtMost(sessionStepLimit)

        // Update text immediately
        //binding.textViewTotalSteps.text = String.format("%d\nTotal Steps", displaySteps.toInt())

        // Cancel any existing animation
        stepAnimator?.cancel()

        val diff = abs(displaySteps - lastDisplayedTotal)
        if (diff >= 0.1f) {
            stepAnimator = ValueAnimator.ofFloat(lastDisplayedTotal, displaySteps)
            stepAnimator?.duration = 200 // Fixed duration for consistency
            stepAnimator?.interpolator = DecelerateInterpolator()

            stepAnimator?.addUpdateListener { animation ->
                val animatedValue = animation.animatedValue as Float
                binding.roundSeekBar.progress = animatedValue.toLong()
            }

            stepAnimator?.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    binding.roundSeekBar.progress = displaySteps.toLong()
                    lastDisplayedTotal = displaySteps
                    stepAnimator = null
                }

                override fun onAnimationCancel(animation: Animator) {
                    binding.roundSeekBar.progress = displaySteps.toLong()
                    lastDisplayedTotal = displaySteps
                    stepAnimator = null
                }
            })

            stepAnimator?.start()
        } else {
            binding.roundSeekBar.progress = displaySteps.toLong()
            lastDisplayedTotal = displaySteps
        }
    }

    private fun updateStepCountUI() {
        if (!isAdded || isDetached) return

        // Cancel any ongoing animation
        stepAnimator?.cancel()
        stepAnimator = null

        val displaySteps = session.sessionStepCount.coerceAtMost(sessionStepLimit)
        val remainingSteps = (sessionStepLimit - displaySteps).toInt()

       // binding.textViewTotalSteps.text = String.format("%d\nTotal Steps", displaySteps.toInt())
        binding.roundSeekBar.progress = displaySteps.toLong()
        lastDisplayedTotal = displaySteps

        val statusText = when {
            displaySteps >= sessionStepLimit -> "Daily Goal Completed!"
            sessionActive -> "Counting... ($remainingSteps steps remaining)"
            displaySteps > 0 -> "Paused at ${displaySteps.toInt()} steps"
            else -> "Tap to start counting steps"
        }

        Log.d(TAG, "Status: $statusText")
    }

    override fun onPermissionsGranted(perms: List<String>) {
        Log.d(TAG, "Permissions granted: ${perms.joinToString()}")
        handler.postDelayed({
            checkGoogleFitPermission()
        }, 300)
    }

    override fun onPermissionsDenied(perms: List<String>) {
        Log.d(TAG, "Permissions denied: ${perms.joinToString()}")
        Toast.makeText(requireContext(), "Location permission is required for step tracking", Toast.LENGTH_LONG).show()
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        Log.d(TAG, "Permissions never asked: ${perms.joinToString()}")
        CommonUtils.openSettingForPermission(requireActivity())
    }

    override fun onSuccess(result: Any) {}

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
        checkAndResetDailySession()
        updateStepCountUI()
        callGetUserDetailsAPI()
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView called")

        stopHandler()
        stepAnimator?.cancel()
        stepAnimator = null

        if (sensorRegistered && sensorListener != null) {
            try {
                Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
                    .remove(sensorListener!!)
                    .addOnSuccessListener {
                        sensorRegistered = false
                        sensorListener = null
                        Log.d(TAG, "Sensor listener removed successfully")
                    }
                    .addOnFailureListener { exception ->
                        Log.e(TAG, "Failed to remove sensor listener: ${exception.localizedMessage}")
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Error removing sensor listener: ${e.message}")
            }
        }
    }
}