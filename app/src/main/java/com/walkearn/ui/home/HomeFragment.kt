package com.walkearn.ui.home

import CommonUtils
import PermissionManager
import Permissions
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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.fitness.Fitness
import com.google.android.gms.fitness.FitnessOptions
import com.google.android.gms.fitness.data.DataPoint
import com.google.android.gms.fitness.data.DataSet
import com.google.android.gms.fitness.data.DataType
import com.google.android.gms.fitness.data.Field
import com.google.android.gms.fitness.request.DataReadRequest
import com.google.android.gms.fitness.request.OnDataPointListener
import com.google.android.gms.fitness.request.SensorRequest
import com.google.android.gms.fitness.result.DataReadResponse
import com.google.android.gms.tasks.OnSuccessListener
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.FitnessDataResponseModel
import com.walkearn.databinding.HomeFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.SubscriptionFragment
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.annotation.Nullable
import kotlin.math.abs

/*
class HomeFragment : BaseFragment<HomeFragmentBinding>() , PermissionManager.PermissionListener,
    OnSuccessListener<Any> {

    var GOOGLE_FIT_PERMISSIONS_REQUEST_CODE: Int = 1
    private val TAG = "MainActivity"
    private var fitnessOptions: FitnessOptions? = null
    private var fitnessDataResponseModel: FitnessDataResponseModel? = null

    // Add these variables to track steps and handle smoother updates
    private var baseStepCount: Float = 0f
    private var lastSensorValue: Float = 0f
    private var sensorRegistered = false

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        initialization()
        checkPermissions()
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun initialization() {
        fitnessDataResponseModel = FitnessDataResponseModel()
    }

    private fun checkPermissions() {
        if (!PermissionManager.hasPermissions(requireContext(), *Permissions.LOCATION_PERMISSION)) {
            PermissionManager.requestPermissions(
                this, this, "",
                *Permissions.LOCATION_PERMISSION
            )
        } else {
            checkGoogleFitPermission()
        }
    }

    private fun checkGoogleFitPermission() {
        fitnessOptions = FitnessOptions.builder()
            .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            //.addDataType(DataType.TYPE_CALORIES_EXPENDED, FitnessOptions.ACCESS_READ)
            //.addDataType(DataType.AGGREGATE_CALORIES_EXPENDED, FitnessOptions.ACCESS_READ)
            //.addDataType(DataType.TYPE_DISTANCE_DELTA, FitnessOptions.ACCESS_READ)
            //.addDataType(DataType.AGGREGATE_DISTANCE_DELTA, FitnessOptions.ACCESS_READ)
            .build()
        val account: GoogleSignInAccount = getGoogleAccount()

        if (!GoogleSignIn.hasPermissions(account, fitnessOptions!!)) {
            GoogleSignIn.requestPermissions(
                this,
                GOOGLE_FIT_PERMISSIONS_REQUEST_CODE,
                account,
                fitnessOptions!!
            )
        } else {
            startDataReading()
        }
    }

    private fun startDataReading() {
        // First get the daily total to set as a base
        getTodayData()

        // Then subscribe to real-time updates
        subscribeAndGetRealTimeData(DataType.TYPE_STEP_COUNT_DELTA)
    }

    private fun subscribeAndGetRealTimeData(dataType: DataType) {
        Fitness.getRecordingClient(requireActivity(), getGoogleAccount())
            .subscribe(dataType)
            .addOnSuccessListener { aVoid: Void? ->
                Log.e(TAG, "Subscribed to $dataType")
                if (!sensorRegistered) {
                    getDataUsingSensor(dataType)
                }
            }
            .addOnFailureListener { e: Exception ->
                Log.e(TAG, "Subscription Failure: ${e.localizedMessage}")
            }
    }

    private fun getTodayData() {
        // Reset the base step count before getting new history
        baseStepCount = 0f

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readDailyTotal(DataType.TYPE_STEP_COUNT_DELTA)
            .addOnSuccessListener(this)
        *//*Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readDailyTotal(DataType.TYPE_DISTANCE_DELTA)
            .addOnSuccessListener(this)*//*

    }

    private fun getGoogleAccount(): GoogleSignInAccount {
        return GoogleSignIn.getAccountForExtension(requireContext(), fitnessOptions!!)
    }

    override fun onSuccess(result: Any) {
        when (result) {
            is DataSet -> {
                getDataFromDataSet(result)
            }
            is DataReadResponse -> {
                processHistoricalData(result)
            }
        }
    }

    private fun processHistoricalData(response: DataReadResponse) {
        fitnessDataResponseModel?.steps = 0f
        fitnessDataResponseModel?.distance = 0f

        val bucketList = response.buckets
        if (!bucketList.isNullOrEmpty()) {
            for (bucket in bucketList) {
                val stepsDataSet = bucket.getDataSet(DataType.TYPE_STEP_COUNT_DELTA)
                if (stepsDataSet != null) {
                    getDataFromDataReadResponse(stepsDataSet)
                }

               *//* val distanceDataSet = bucket.getDataSet(DataType.TYPE_DISTANCE_DELTA)
                if (distanceDataSet != null) {
                    getDataFromDataReadResponse(distanceDataSet)
                }*//*

            }
        }
    }

    private fun getDataFromDataReadResponse(dataSet: DataSet) {
        val dataPoints = dataSet.dataPoints
        for (dataPoint in dataPoints) {
            for (field in dataPoint.dataType.fields) {
                val value = dataPoint.getValue(field).asFloat()

                if (field.name == Field.FIELD_STEPS.name) {
                    // Add to our base step count
                    baseStepCount += value
                    fitnessDataResponseModel!!.steps = baseStepCount
                } *//*else if (field.name == Field.FIELD_DISTANCE.name) {
                    fitnessDataResponseModel!!.distance = (fitnessDataResponseModel!!.distance ?: 0f) + value
                }*//*

            }
        }

        // Update UI on the main thread with the historical data
        requireActivity().runOnUiThread {
            //binding.textViewTotalSteps.text = String.format("%.0f", fitnessDataResponseModel?.steps ?: 0f)
            binding.roundSeekBar.progress = fitnessDataResponseModel?.steps?.toLong() ?:0L
            //binding.textViewTotalBalance.text = String.format("%.2f", fitnessDataResponseModel?.distance ?: 0f)
        }
    }

    private fun getDataFromDataSet(dataSet: DataSet) {
        val dataPoints = dataSet.dataPoints
        for (dataPoint in dataPoints) {
            for (field in dataPoint.dataType.fields) {
                try {
                    // Check the field's format type before attempting conversion
                    val fieldValue = dataPoint.getValue(field)

                    if (field.name == Field.FIELD_STEPS.name) {
                        // Steps are typically integers, so use asInt() instead
                        val steps = fieldValue.asInt().toFloat()
                        baseStepCount = steps
                        fitnessDataResponseModel!!.steps = steps
                        Log.d(TAG, "History steps: $steps")
                    }*//* else if (field.name == Field.FIELD_DISTANCE.name) {
                        // Distance should be a float
                        val distance = fieldValue.asFloat()
                        fitnessDataResponseModel!!.distance = distance
                        Log.d(TAG, "History distance: $distance")
                    }*//*

                } catch (e: Exception) {
                    // Log the error and continue processing other fields
                    Log.e(TAG, "Error processing field ${field.name}: ${e.message}")
                }
            }
        }

        // Update UI on the main thread with the historical data
        requireActivity().runOnUiThread {
            //binding.textViewTotalSteps.text = String.format("%.0f", fitnessDataResponseModel?.steps ?: 0f)
            binding.roundSeekBar.progress = fitnessDataResponseModel?.steps?.toLong() ?:0L
            //binding.textViewTotalBalance.text = String.format("%.2f", fitnessDataResponseModel?.distance ?: 0f)
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        @Nullable data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            startDataReading()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        PermissionManager.onRequestPermissionsResult(
            this,
            this,
            requestCode,
            permissions,
            grantResults
        )
    }

    private var sensorListener: OnDataPointListener? = null

    private var accumulatedSensorSteps = 0f  // Track accumulated steps from sensor

    private fun getDataUsingSensor(dataType: DataType) {
        sensorRegistered = true
        accumulatedSensorSteps = 0f  // Reset accumulated steps when registering new sensor

        // Create the listener callback
        sensorListener = OnDataPointListener { dataPoint ->
            // Extract the step value from the datapoint
            val currentStepDelta = dataPoint.getValue(Field.FIELD_STEPS).asInt().toFloat()

            // Only process if we have a positive step count
            if (currentStepDelta > 0) {
                // Update last sensor value
                lastSensorValue = currentStepDelta

                // Accumulate steps from sensor
                accumulatedSensorSteps += currentStepDelta

                // Calculate new total (base count from history + accumulated steps from sensor)
                val newTotalSteps = baseStepCount + accumulatedSensorSteps

                // Update the model with the accumulated steps
                fitnessDataResponseModel?.steps = newTotalSteps

                // Update UI on the main thread
                requireActivity().runOnUiThread {
                    //Log.d(TAG, "Real-time steps update: $currentStepDelta, Accumulated: $accumulatedSensorSteps, Total: $newTotalSteps")
                    //binding.textViewTotalSteps.text = String.format("%.0f", newTotalSteps)
                    binding.roundSeekBar.progress = fitnessDataResponseModel?.steps?.toLong() ?:0L

                }
            }
        }

        // Register the listener
        Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
            .add(
                SensorRequest.Builder()
                    .setDataType(dataType)
                    .setSamplingRate(1, TimeUnit.SECONDS) // Ensure regular updates
                    .setAccuracyMode(SensorRequest.ACCURACY_MODE_HIGH) // Use constant instead of raw number
                    .build(),
                sensorListener!!
            )
            .addOnSuccessListener {
                Log.d(TAG, "Sensor listener registered successfully")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to register sensor listener: ${e.localizedMessage}")
                sensorRegistered = false
            }
    }


    // Make sure to unregister listeners when fragment is destroyed
    override fun onDestroyView() {
        super.onDestroyView()
        if (sensorRegistered && sensorListener != null) {
            try {
                Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
                    .remove(sensorListener!!)
                    .addOnSuccessListener {
                        Log.d(TAG, "Sensor listener removed successfully")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to remove sensor listener: ${e.localizedMessage}")
                    }
                sensorRegistered = false
                sensorListener = null
            } catch (e: Exception) {
                Log.e(TAG, "Error unregistering sensor: ${e.localizedMessage}")
            }
        }
    }

    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            it.isSelected = !it.isSelected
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
            navigator.loadActivity(IsolatedActivity::class.java, WalletFragment::class.java).start()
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

    private fun setUpData() = with(binding) {
        textViewUserGreetings.text = String.format("%s", "Hello! John")
        textViewTotalSteps.text = String.format("%s", "0\nTotal Steps")
        textViewTotalBalance.text = String.format("%s", "0\nTotal Balance")
        textViewLevel.text = String.format("%s", "Bronze Level")
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewUserGreetings, textViewUserGreetings.text.toString()
        ).setTextColor(
            R.color.white, "Hello!"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Hello!"
        ).build()

        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Steps"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Steps"
        ).build()

        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Balance"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Balance"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Balance"
        ).build()
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    override fun onPermissionsGranted(perms: List<String>) {
        if (perms != null && perms.size == Permissions.LOCATION_PERMISSION.size) {
            checkGoogleFitPermission()
        }
    }

    override fun onPermissionsDenied(perms: List<String>) {
        if (perms.size > 0) {
            PermissionManager.requestPermissions(this, this, "", *Permissions.LOCATION_PERMISSION)
        }
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        CommonUtils.openSettingForPermission(requireActivity())
    }
}*//*
class HomeFragment : BaseFragment<HomeFragmentBinding>() , PermissionManager.PermissionListener,
    OnSuccessListener<Any> {

    var GOOGLE_FIT_PERMISSIONS_REQUEST_CODE: Int = 1
    private val TAG = "MainActivity"
    private var fitnessOptions: FitnessOptions? = null
    private var fitnessDataResponseModel: FitnessDataResponseModel? = null

    // Improved step tracking variables
    private var baseStepCount: Float = 0f     // Steps from history
    private var lastDisplayedTotal: Float = 0f // Last value shown in UI
    private var lastSensorTimestamp: Long = 0L // Track last sensor update time
    private var sensorRegistered = false

    // Handler for smoother UI updates
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = Runnable { updateUI() }
    private val UI_UPDATE_INTERVAL = 500L // Update UI every 500ms

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        initialization()
        checkPermissions()
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun initialization() {
        fitnessDataResponseModel = FitnessDataResponseModel()
    }

    private fun checkPermissions() {
        if (!PermissionManager.hasPermissions(requireContext(), *Permissions.LOCATION_PERMISSION)) {
            PermissionManager.requestPermissions(
                this, this, "",
                *Permissions.LOCATION_PERMISSION
            )
        } else {
            checkGoogleFitPermission()
        }
    }

    private fun checkGoogleFitPermission() {
        fitnessOptions = FitnessOptions.builder()
            .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .build()
        val account: GoogleSignInAccount = getGoogleAccount()

        if (!GoogleSignIn.hasPermissions(account, fitnessOptions!!)) {
            GoogleSignIn.requestPermissions(
                this,
                GOOGLE_FIT_PERMISSIONS_REQUEST_CODE,
                account,
                fitnessOptions!!
            )
        } else {
            startDataReading()
        }
    }

    private fun startDataReading() {
        // First get the daily total to set as a base
        getTodayData()

        // Wait a moment for history to load before starting real-time updates
        handler.postDelayed({
            // Then subscribe to real-time updates
            subscribeAndGetRealTimeData(DataType.TYPE_STEP_COUNT_DELTA)
        }, 1000)
    }

    private fun subscribeAndGetRealTimeData(dataType: DataType) {
        Fitness.getRecordingClient(requireActivity(), getGoogleAccount())
            .subscribe(dataType)
            .addOnSuccessListener { aVoid: Void? ->
                Log.e(TAG, "Subscribed to $dataType")
                if (!sensorRegistered) {
                    getDataUsingSensor(dataType)
                }
            }
            .addOnFailureListener { e: Exception ->
                Log.e(TAG, "Subscription Failure: ${e.localizedMessage}")
            }
    }

    private fun getTodayData() {
        // Reset the base step count before getting new history
        baseStepCount = 0f

        // Get today's step history
        val startTime = getStartOfDay()
        val endTime = Calendar.getInstance().timeInMillis

        val readRequest = DataReadRequest.Builder()
            .aggregate(DataType.TYPE_STEP_COUNT_DELTA, DataType.AGGREGATE_STEP_COUNT_DELTA)
            .bucketByTime(1, TimeUnit.DAYS)
            .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
            .build()

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readData(readRequest)
            .addOnSuccessListener(this)
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to read history data: ${e.localizedMessage}")

                // Fallback to daily total if aggregation fails
                Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
                    .readDailyTotal(DataType.TYPE_STEP_COUNT_DELTA)
                    .addOnSuccessListener(this)
                    .addOnFailureListener { e2 ->
                        Log.e(TAG, "Failed to read daily total: ${e2.localizedMessage}")
                    }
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

    private fun getGoogleAccount(): GoogleSignInAccount {
        return GoogleSignIn.getAccountForExtension(requireContext(), fitnessOptions!!)
    }

    override fun onSuccess(result: Any) {
        when (result) {
            is DataSet -> {
                getDataFromDataSet(result)
            }
            is DataReadResponse -> {
                processHistoricalData(result)
            }
        }
    }

    private fun processHistoricalData(response: DataReadResponse) {
        var totalSteps = 0f

        val bucketList = response.buckets
        if (!bucketList.isNullOrEmpty()) {
            for (bucket in bucketList) {
                val stepsDataSet = bucket.getDataSet(DataType.AGGREGATE_STEP_COUNT_DELTA)
                if (stepsDataSet != null) {
                    for (dataPoint in stepsDataSet.dataPoints) {
                        for (field in dataPoint.dataType.fields) {
                            if (field.name == Field.FIELD_STEPS.name) {
                                try {
                                    totalSteps += dataPoint.getValue(field).asInt()
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error processing step field: ${e.message}")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Check for datasets directly in the response
            for (dataSet in response.dataSets) {
                for (dataPoint in dataSet.dataPoints) {
                    for (field in dataPoint.dataType.fields) {
                        if (field.name == Field.FIELD_STEPS.name) {
                            try {
                                totalSteps += dataPoint.getValue(field).asInt()
                            } catch (e: Exception) {
                                Log.e(TAG, "Error processing step field: ${e.message}")
                            }
                        }
                    }
                }
            }
        }

        // Set the base step count from history
        baseStepCount = totalSteps
        fitnessDataResponseModel!!.steps = baseStepCount
        lastDisplayedTotal = baseStepCount // Initialize last displayed value

        Log.d(TAG, "Historical base step count: $baseStepCount")

        // Update UI on the main thread with the historical data
        requireActivity().runOnUiThread {
            updateUI()
        }
    }

    private fun getDataFromDataSet(dataSet: DataSet) {
        val dataPoints = dataSet.dataPoints
        for (dataPoint in dataPoints) {
            for (field in dataPoint.dataType.fields) {
                try {
                    if (field.name == Field.FIELD_STEPS.name) {
                        val steps = dataPoint.getValue(field).asInt().toFloat()
                        baseStepCount = steps
                        fitnessDataResponseModel!!.steps = steps
                        lastDisplayedTotal = steps
                        Log.d(TAG, "Daily total steps: $steps")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing field ${field.name}: ${e.message}")
                }
            }
        }

        // Update UI on the main thread
        requireActivity().runOnUiThread {
            updateUI()
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        @Nullable data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            startDataReading()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        PermissionManager.onRequestPermissionsResult(
            this,
            this,
            requestCode,
            permissions,
            grantResults
        )
    }

    private var sensorListener: OnDataPointListener? = null
    private var accumulatedSensorSteps = 0f  // Track accumulated steps from sensor since last history sync

    private fun getDataUsingSensor(dataType: DataType) {
        sensorRegistered = true
        accumulatedSensorSteps = 0f  // Reset accumulated steps when registering new sensor
        lastSensorTimestamp = System.currentTimeMillis()

        // Create the listener callback
        sensorListener = OnDataPointListener { dataPoint ->
            // Extract the step value from the datapoint
            val currentStepDelta = dataPoint.getValue(Field.FIELD_STEPS).asInt().toFloat()

            // Only process if we have a positive step count
            if (currentStepDelta > 0) {
                // Calculate time since last update
                val currentTime = System.currentTimeMillis()
                val timeSinceLastUpdate = currentTime - lastSensorTimestamp
                lastSensorTimestamp = currentTime

                // Add the new steps to our accumulated count
                accumulatedSensorSteps += currentStepDelta

                // Calculate total steps (base + accumulated)
                val newTotalSteps = baseStepCount + accumulatedSensorSteps
                fitnessDataResponseModel?.steps = newTotalSteps

                // Log for debugging
                Log.d(TAG, "Step delta: $currentStepDelta, Accumulated: $accumulatedSensorSteps, Total: $newTotalSteps")

                // Schedule UI update if not already scheduled
                handler.removeCallbacks(updateRunnable)
                handler.postDelayed(updateRunnable, 100) // Small delay for smoother updates

                // Check if we should resync with history
                // Resync with history every 5 minutes to avoid drift
                if (timeSinceLastUpdate > 5 * 60 * 1000) {
                    Log.d(TAG, "It's been 5 minutes, resyncing with history...")
                    getTodayData() // This will reset baseStepCount and accumulatedSensorSteps
                }
            }
        }

        // Register the listener with more frequent updates
        Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
            .add(
                SensorRequest.Builder()
                    .setDataType(dataType)
                    .setSamplingRate(1, TimeUnit.SECONDS) // Request updates every second
                    .setFastestRate(100, TimeUnit.MILLISECONDS) // Accept updates as fast as 10 per second
                    .setAccuracyMode(SensorRequest.ACCURACY_MODE_HIGH)
                    .build(),
                sensorListener!!
            )
            .addOnSuccessListener {
                Log.d(TAG, "Sensor listener registered successfully")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to register sensor listener: ${e.localizedMessage}")
                sensorRegistered = false
            }

        // Start a periodic UI update in case we miss some sensor events
        startPeriodicUIUpdates()
    }

    private fun startPeriodicUIUpdates() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (isAdded && !isDetached) {
                    updateUI()
                    handler.postDelayed(this, UI_UPDATE_INTERVAL)
                }
            }
        }, UI_UPDATE_INTERVAL)
    }

    private fun updateUI() {
        if (!isAdded || isDetached) return // Don't update if fragment is not attached

        val currentSteps = fitnessDataResponseModel?.steps ?: 0f

        // Only update the UI if the step count has changed
        if (currentSteps != lastDisplayedTotal) {
            // Update the UI with the new step count
            binding.apply {
                // Update text view if you're using it
                // textViewTotalSteps.text = String.format("%.0f", currentSteps)

                // Update the seekbar with smooth animation if difference is significant
                val diff = abs(currentSteps - lastDisplayedTotal)
                if (diff > 0) {
                    if (diff > 10) {
                        // Big change, update immediately
                        roundSeekBar.progress = currentSteps.toLong()
                    } else {
                        // Small change, animate smoothly
                        val animator = ValueAnimator.ofInt(lastDisplayedTotal.toInt(), currentSteps.toInt())
                        animator.duration = 500
                        animator.addUpdateListener { animation ->
                            val animatedValue = animation.animatedValue as Int
                            roundSeekBar.progress = animatedValue.toLong()
                        }
                        animator.start()
                    }
                }
            }

            // Update the last displayed value
            lastDisplayedTotal = currentSteps
        }
    }

    // Make sure to unregister listeners and callbacks when fragment is destroyed
    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null) // Remove all pending callbacks

        if (sensorRegistered && sensorListener != null) {
            try {
                Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
                    .remove(sensorListener!!)
                    .addOnSuccessListener {
                        Log.d(TAG, "Sensor listener removed successfully")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to remove sensor listener: ${e.localizedMessage}")
                    }
                sensorRegistered = false
                sensorListener = null
            } catch (e: Exception) {
                Log.e(TAG, "Error unregistering sensor: ${e.localizedMessage}")
            }
        }
    }

    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            it.isSelected = !it.isSelected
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
            navigator.loadActivity(IsolatedActivity::class.java, WalletFragment::class.java).start()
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

    private fun setUpData() = with(binding) {
        textViewUserGreetings.text = String.format("%s", "Hello! John")
        textViewTotalSteps.text = String.format("%s", "0\nTotal Steps")
        textViewTotalBalance.text = String.format("%s", "0\nTotal Balance")
        textViewLevel.text = String.format("%s", "Bronze Level")
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewUserGreetings, textViewUserGreetings.text.toString()
        ).setTextColor(
            R.color.white, "Hello!"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Hello!"
        ).build()

        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Steps"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Steps"
        ).build()

        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Balance"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Balance"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Balance"
        ).build()
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    override fun onPermissionsGranted(perms: List<String>) {
        if (perms != null && perms.size == Permissions.LOCATION_PERMISSION.size) {
            checkGoogleFitPermission()
        }
    }

    override fun onPermissionsDenied(perms: List<String>) {
        if (perms.size > 0) {
            PermissionManager.requestPermissions(this, this, "", *Permissions.LOCATION_PERMISSION)
        }
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        CommonUtils.openSettingForPermission(requireActivity())
    }
}*/


/*
class HomeFragment : BaseFragment<HomeFragmentBinding>(), PermissionManager.PermissionListener,
    OnSuccessListener<Any> {

    var GOOGLE_FIT_PERMISSIONS_REQUEST_CODE: Int = 1
    private val TAG = "MainActivity"
    private var fitnessOptions: FitnessOptions? = null
    private var fitnessDataResponseModel: FitnessDataResponseModel? = null

    // Improved step tracking variables
    private var baseStepCount: Float = 0f     // Steps from history
    private var lastDisplayedTotal: Float = 0f // Last value shown in UI
    private var lastSensorTimestamp: Long = 0L // Track last sensor update time
    private var sensorRegistered = false

    // Handler for smoother UI updates
    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = Runnable { updateUI() }
    private val UI_UPDATE_INTERVAL = 500L // Update UI every 500ms

    // 1. Add SharedPreferences to store step data - add inside class body

    // Constants for SharedPreferences
    private val PREFS_NAME = "FitnessStepPrefs"
    private val KEY_BASE_STEP_COUNT = "baseStepCount"
    private val KEY_LAST_SYNC_TIME = "lastSyncTime"

    // Helper method to save step data to SharedPreferences
    private fun saveStepData() {
        val prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().apply {
            putFloat(KEY_BASE_STEP_COUNT, baseStepCount)
            putLong(KEY_LAST_SYNC_TIME, lastSensorTimestamp)
            apply()
        }
        Log.d(TAG, "Saved step data: baseStepCount=$baseStepCount, time=$lastSensorTimestamp")
    }

    // Helper method to load step data from SharedPreferences
    private fun loadStepData(): Boolean {
        val prefs = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedBaseSteps = prefs.getFloat(KEY_BASE_STEP_COUNT, -1f)
        val savedTime = prefs.getLong(KEY_LAST_SYNC_TIME, 0L)

        // Only load if we have saved data and it's from today
        if (savedBaseSteps >= 0 && isFromToday(savedTime)) {
            baseStepCount = savedBaseSteps
            lastSensorTimestamp = savedTime
            fitnessDataResponseModel?.steps = baseStepCount
            lastDisplayedTotal = baseStepCount

            Log.d(TAG, "Loaded saved step data: baseStepCount=$baseStepCount")
            return true
        }
        return false
    }

    // Check if timestamp is from today
    private fun isFromToday(timestamp: Long): Boolean {
        if (timestamp == 0L) return false

        val today = Calendar.getInstance()
        val savedDate = Calendar.getInstance()
        savedDate.timeInMillis = timestamp

        return today.get(Calendar.YEAR) == savedDate.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == savedDate.get(Calendar.DAY_OF_YEAR)
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        initialization()
        setUpData()
        setTextDecoration()
        setClickListener()

        // Add some initial delay to allow the UI to fully initialize
        handler.postDelayed({
            checkPermissions()
        }, 500)
    }

    private fun initialization() {
        fitnessDataResponseModel = FitnessDataResponseModel()
    }

    private fun checkPermissions() {
        if (!PermissionManager.hasPermissions(requireContext(), *Permissions.LOCATION_PERMISSION)) {
            PermissionManager.requestPermissions(
                this, this, "",
                *Permissions.LOCATION_PERMISSION
            )
        } else {
            checkGoogleFitPermission()
        }
    }

    private fun checkGoogleFitPermission() {
        fitnessOptions = FitnessOptions.builder()
            .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .addDataType(DataType.AGGREGATE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
            .build()
        val account: GoogleSignInAccount = getGoogleAccount()

        if (!GoogleSignIn.hasPermissions(account, fitnessOptions!!)) {
            GoogleSignIn.requestPermissions(
                this,
                GOOGLE_FIT_PERMISSIONS_REQUEST_CODE,
                account,
                fitnessOptions!!
            )
        } else {
            startDataReading()
        }
    }

    private fun startDataReading() {
        // First try to load saved data
        if (loadStepData()) {
            // If we successfully loaded saved data, update UI immediately
            handler.post { updateUI() }

            // Still start real-time updates, but don't need to fetch history again
            handler.postDelayed({
                subscribeAndGetRealTimeData(DataType.TYPE_STEP_COUNT_DELTA)
            }, 500)
        } else {
            // No saved data or not from today, get fresh data
            getTodayData()

            // Wait for history to load before starting real-time updates
            handler.postDelayed({
                subscribeAndGetRealTimeData(DataType.TYPE_STEP_COUNT_DELTA)
            }, 1500)
        }
    }



    private fun subscribeAndGetRealTimeData(dataType: DataType) {
        Fitness.getRecordingClient(requireActivity(), getGoogleAccount())
            .subscribe(dataType)
            .addOnSuccessListener { aVoid: Void? ->
                Log.e(TAG, "Subscribed to $dataType")
                if (!sensorRegistered) {
                    getDataUsingSensor(dataType)
                }
            }
            .addOnFailureListener { e: Exception ->
                Log.e(TAG, "Subscription Failure: ${e.localizedMessage}")
            }
    }

    // Method to try multiple history loading approaches to ensure we get the data
    private fun loadHistoryWithMultipleMethods() {
        Log.d(TAG, "Attempting to load step history with multiple methods")

        // Method 1: Try to get aggregate step data first (most reliable)
        val startTime = getStartOfDay()
        val endTime = Calendar.getInstance().timeInMillis

        val readRequest = DataReadRequest.Builder()
            .aggregate(DataType.TYPE_STEP_COUNT_DELTA, DataType.AGGREGATE_STEP_COUNT_DELTA)
            .bucketByTime(1, TimeUnit.DAYS)
            .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
            .build()

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readData(readRequest)
            .addOnSuccessListener { response ->
                processHistoricalData(response)
                Log.d(TAG, "Successfully loaded history with aggregate method, steps: ${fitnessDataResponseModel?.steps ?: 0}")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to read aggregate history data: ${e.localizedMessage}")

                // Method 2: Try daily total as fallback
                loadHistoryWithDailyTotal()
            }
    }

    // Fallback method using readDailyTotal
    private fun loadHistoryWithDailyTotal() {
        Log.d(TAG, "Attempting to load step history with daily total")

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readDailyTotal(DataType.TYPE_STEP_COUNT_DELTA)
            .addOnSuccessListener { dataSet ->
                getDataFromDataSet(dataSet)
                Log.d(TAG, "Successfully loaded history with daily total, steps: ${fitnessDataResponseModel?.steps ?: 0}")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to read daily total: ${e.localizedMessage}")

                // Method 3: Last resort - try to get raw history data
                loadRawHistoryData()
            }
    }



    // Last resort method to get any step data we can find
    private fun loadRawHistoryData() {
        Log.d(TAG, "Attempting to load raw step history data")

        val startTime = getStartOfDay()
        val endTime = Calendar.getInstance().timeInMillis

        val readRequest = DataReadRequest.Builder()
            .read(DataType.TYPE_STEP_COUNT_DELTA)
            .setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
            .build()

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readData(readRequest)
            .addOnSuccessListener { response ->
                var totalSteps = 0f

                for (dataSet in response.dataSets) {
                    for (dataPoint in dataSet.dataPoints) {
                        for (field in dataPoint.dataType.fields) {
                            if (field.name == Field.FIELD_STEPS.name) {
                                try {
                                    val steps = dataPoint.getValue(field).asInt()
                                    totalSteps += steps
                                    Log.d(TAG, "Found step datapoint with $steps steps")
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error processing raw step data: ${e.message}")
                                }
                            }
                        }
                    }
                }

                if (totalSteps > 0) {
                    baseStepCount = totalSteps
                    fitnessDataResponseModel?.steps = totalSteps
                    lastDisplayedTotal = totalSteps

                    Log.d(TAG, "Successfully loaded raw history data with $totalSteps steps")
                    requireActivity().runOnUiThread { updateUI() }
                } else {
                    Log.e(TAG, "No step data found in raw history")
                    checkActivityRecognition()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to read raw history data: ${e.localizedMessage}")
                checkActivityRecognition()
            }
    }

    // Final attempt - try to use Activity Recognition as an alternate source
    private fun checkActivityRecognition() {
        Log.d(TAG, "Could not load any history data. Starting with zero steps and monitoring for changes")
        // Start with zero steps but make sure sensor is registered properly
        baseStepCount = 0f
        fitnessDataResponseModel?.steps = 0f
        lastDisplayedTotal = 0f

        // Force UI update with what we have (likely zero)
        requireActivity().runOnUiThread { updateUI() }

        // Double check that sensor is properly registered
        if (!sensorRegistered) {
            handler.postDelayed({
                subscribeAndGetRealTimeData(DataType.TYPE_STEP_COUNT_DELTA)
            }, 500)
        }
    }
    private fun getTodayData() {
        // Reset the base step count before getting new history
        baseStepCount = 0f

        // Show loading or initial state
        requireActivity().runOnUiThread {
            binding.roundSeekBar.progress = 0
            // You might want to show a loading indicator here
        }

        // Get today's step history using multiple methods for reliability
        loadHistoryWithMultipleMethods()
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getGoogleAccount(): GoogleSignInAccount {
        return GoogleSignIn.getAccountForExtension(requireContext(), fitnessOptions!!)
    }

    override fun onSuccess(result: Any) {
        when (result) {
            is DataSet -> {
                getDataFromDataSet(result)
            }

            is DataReadResponse -> {
                processHistoricalData(result)
            }
        }
    }

    private fun processHistoricalData(response: DataReadResponse) {
        var totalSteps = 0f

        Log.d(TAG, "Processing historical data response")

        val bucketList = response.buckets
        if (!bucketList.isNullOrEmpty()) {
            Log.d(TAG, "Found ${bucketList.size} buckets in historical data")
            for (bucket in bucketList) {
                val stepsDataSet = bucket.getDataSet(DataType.AGGREGATE_STEP_COUNT_DELTA)
                if (stepsDataSet != null) {
                    for (dataPoint in stepsDataSet.dataPoints) {
                        for (field in dataPoint.dataType.fields) {
                            if (field.name == Field.FIELD_STEPS.name) {
                                try {
                                    val steps = dataPoint.getValue(field).asInt()
                                    totalSteps += steps
                                    Log.d(TAG, "Found step bucket with $steps steps")
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error processing step field: ${e.message}")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Check for datasets directly in the response
            Log.d(TAG, "No buckets found, checking for datasets directly")
            for (dataSet in response.dataSets) {
                for (dataPoint in dataSet.dataPoints) {
                    for (field in dataPoint.dataType.fields) {
                        if (field.name == Field.FIELD_STEPS.name) {
                            try {
                                val steps = dataPoint.getValue(field).asInt()
                                totalSteps += steps
                                Log.d(TAG, "Found step datapoint with $steps steps")
                            } catch (e: Exception) {
                                Log.e(TAG, "Error processing step field: ${e.message}")
                            }
                        }
                    }
                }
            }
        }

        // Set the base step count from history
        baseStepCount = totalSteps
        fitnessDataResponseModel!!.steps = baseStepCount
        lastDisplayedTotal = baseStepCount // Initialize last displayed value

        Log.d(TAG, "Historical base step count: $baseStepCount")

        // Update UI immediately on the main thread with the historical data
        requireActivity().runOnUiThread {
            updateUI()
        }

        saveStepData()

    }

    private fun getDataFromDataSet(dataSet: DataSet) {
        Log.d(TAG, "Processing single dataset for step data")
        var totalSteps = 0f
        var dataPointCount = 0

        val dataPoints = dataSet.dataPoints
        for (dataPoint in dataPoints) {
            dataPointCount++
            for (field in dataPoint.dataType.fields) {
                try {
                    if (field.name == Field.FIELD_STEPS.name) {
                        val steps = dataPoint.getValue(field).asInt().toFloat()
                        totalSteps += steps
                        Log.d(TAG, "Found step datapoint with $steps steps")
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error processing field ${field.name}: ${e.message}")
                }
            }
        }

        Log.d(TAG, "Processed $dataPointCount datapoints with total of $totalSteps steps")

        // Only update if we found steps
        if (totalSteps > 0) {
            baseStepCount = totalSteps
            fitnessDataResponseModel!!.steps = totalSteps
            lastDisplayedTotal = totalSteps

            // Update UI immediately on the main thread
            requireActivity().runOnUiThread {
                Log.d(TAG, "Updating UI with $totalSteps steps")
                updateUI()
            }
            saveStepData()

        } else {
            Log.d(TAG, "No steps found in dataset, trying raw history data")
            loadRawHistoryData()
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        @Nullable data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            Log.d(TAG, "Google Fit permissions granted, starting data reading")
            startDataReading()
        } else {
            Log.e(TAG, "Google Fit permission not granted, resultCode: $resultCode")
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        PermissionManager.onRequestPermissionsResult(
            this,
            this,
            requestCode,
            permissions,
            grantResults
        )
    }

    private var sensorListener: OnDataPointListener? = null
    private var accumulatedSensorSteps =
        0f  // Track accumulated steps from sensor since last history sync

    private fun getDataUsingSensor(dataType: DataType) {
        sensorRegistered = true
        accumulatedSensorSteps = 0f  // Reset accumulated steps when registering new sensor
        lastSensorTimestamp = System.currentTimeMillis()

        // Create the listener callback
        sensorListener = OnDataPointListener { dataPoint ->
            // Extract the step value from the datapoint
            val currentStepDelta = dataPoint.getValue(Field.FIELD_STEPS).asInt().toFloat()

            // Only process if we have a positive step count
            if (currentStepDelta > 0) {
                // Calculate time since last update
                val currentTime = System.currentTimeMillis()
                val timeSinceLastUpdate = currentTime - lastSensorTimestamp
                lastSensorTimestamp = currentTime

                // Add the new steps to our accumulated count
                accumulatedSensorSteps += currentStepDelta

                // Calculate total steps (base + accumulated)
                val newTotalSteps = baseStepCount + accumulatedSensorSteps
                fitnessDataResponseModel?.steps = newTotalSteps

                // Log for debugging
                Log.d(
                    TAG,
                    "Step delta: $currentStepDelta, Accumulated: $accumulatedSensorSteps, Total: $newTotalSteps"
                )

                // Schedule UI update if not already scheduled
                handler.removeCallbacks(updateRunnable)
                handler.postDelayed(updateRunnable, 100) // Small delay for smoother updates

                // Check if we should resync with history
                // Resync with history every 5 minutes to avoid drift
                // Save data every minute or when we get significant steps
                if (timeSinceLastUpdate > 60 * 1000 || currentStepDelta > 100) {
                    saveStepData()
                }
            }
        }

        // Register the listener with more frequent updates
        Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
            .add(
                SensorRequest.Builder()
                    .setDataType(dataType)
                    .setSamplingRate(1, TimeUnit.SECONDS) // Request updates every second
                    .setFastestRate(
                        100,
                        TimeUnit.MILLISECONDS
                    ) // Accept updates as fast as 10 per second
                    .setAccuracyMode(SensorRequest.ACCURACY_MODE_HIGH)
                    .build(),
                sensorListener!!
            )
            .addOnSuccessListener {
                Log.d(TAG, "Sensor listener registered successfully")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to register sensor listener: ${e.localizedMessage}")
                sensorRegistered = false
            }

        // Start a periodic UI update in case we miss some sensor events
        startPeriodicUIUpdates()
    }

    private fun startPeriodicUIUpdates() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (isAdded && !isDetached) {
                    updateUI()
                    handler.postDelayed(this, UI_UPDATE_INTERVAL)
                }
            }
        }, UI_UPDATE_INTERVAL)
    }

    private fun updateUI() {
        if (!isAdded || isDetached) return // Don't update if fragment is not attached

        val currentSteps = fitnessDataResponseModel?.steps ?: 0f

        // Reduce log frequency by only logging significant changes
        if (abs(currentSteps - lastDisplayedTotal) > 5) {
            Log.d(TAG, "Updating UI with current steps: $currentSteps, last displayed: $lastDisplayedTotal")
        }

        // Only update the UI if the step count has changed
        if (abs(currentSteps - lastDisplayedTotal) >= 1) {
            try {
                // Update text view if you're using it
                // textViewTotalSteps.text = String.format("%.0f", currentSteps)

                // Update the seekbar with smooth animation if difference is significant
                val diff = abs(currentSteps - lastDisplayedTotal)
               // if (diff > 20 || lastDisplayedTotal == 0f) {
                    binding.apply {
                        if (diff > 20 || lastDisplayedTotal == 0f) {
                            // Big change or initial load, update immediately
                            Log.d(
                                TAG,
                                "Big change or initial load ($diff steps), updating immediately"
                            )
                            roundSeekBar.progress = currentSteps.toLong()
                        } else {
                            // Small change, animate smoothly
                            Log.d(TAG, "Small change ($diff steps), animating")
                            val animator = ValueAnimator.ofInt(
                                lastDisplayedTotal.toInt(),
                                currentSteps.toInt()
                            )
                            animator.duration = 500
                            animator.addUpdateListener { animation ->
                                val animatedValue = animation.animatedValue as Int
                                roundSeekBar.progress = animatedValue.toLong()
                            }
                            animator.start()
                        }
                    }
             //   }

                // Update the last displayed value
                lastDisplayedTotal = currentSteps
            } catch (e: Exception) {
                Log.e(TAG, "Error updating UI: ${e.message}", e)
            }
        }
    }

    // Make sure to unregister listeners and callbacks when fragment is destroyed
    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null) // Remove all pending callbacks

        if (sensorRegistered && sensorListener != null) {
            try {
                Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
                    .remove(sensorListener!!)
                    .addOnSuccessListener {
                        Log.d(TAG, "Sensor listener removed successfully")
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Failed to remove sensor listener: ${e.localizedMessage}")
                    }
                sensorRegistered = false
                sensorListener = null
            } catch (e: Exception) {
                Log.e(TAG, "Error unregistering sensor: ${e.localizedMessage}")
            }
        }
    }

    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            it.isSelected = !it.isSelected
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
            navigator.loadActivity(IsolatedActivity::class.java, WalletFragment::class.java).start()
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

    private fun setUpData() = with(binding) {
        textViewUserGreetings.text = String.format("%s", "Hello! John")
        textViewTotalSteps.text = String.format("%s", "0\nTotal Steps")
        textViewTotalBalance.text = String.format("%s", "0\nTotal Balance")
        textViewLevel.text = String.format("%s", "Bronze Level")
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewUserGreetings, textViewUserGreetings.text.toString()
        ).setTextColor(
            R.color.white, "Hello!"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Hello!"
        ).build()

        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Steps"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Steps"
        ).build()

        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Balance"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Balance"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Balance"
        ).build()
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    override fun onPermissionsGranted(perms: List<String>) {
        if (perms != null && perms.size == Permissions.LOCATION_PERMISSION.size) {
            checkGoogleFitPermission()
        }
    }

    override fun onPermissionsDenied(perms: List<String>) {
        if (perms.size > 0) {
            PermissionManager.requestPermissions(this, this, "", *Permissions.LOCATION_PERMISSION)
        }
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        CommonUtils.openSettingForPermission(requireActivity())
    }
}*/

@AndroidEntryPoint
class HomeFragment : BaseFragment<HomeFragmentBinding>(), PermissionManager.PermissionListener,
                     OnSuccessListener<Any> {

    private val loginViewModel: LoginViewModel by viewModels()
    private val TAG = "HomeFragment"
    var GOOGLE_FIT_PERMISSIONS_REQUEST_CODE: Int = 1
    private var fitnessOptions: FitnessOptions? = null
    private var fitnessDataResponseModel: FitnessDataResponseModel? = null

    // Step tracking variables with improved definitions
    private var historyStepCount: Float = 0f      // Steps from Google Fit history
    private var realtimeStepCount: Float = 0f     // Steps from real-time sensor since app start
    private var lastTotalStepCount: Float = 0f    // Last total step count displayed in UI
    private var lastSensorTimestamp: Long = 0L    // Track last sensor update time
    private var sensorRegistered = false

    // UI update management
    private val handler = Handler(Looper.getMainLooper())
    private val UI_UPDATE_INTERVAL = 300L  // Reduced to 300ms for smoother updates
    private var updateRunnablePending = false
    private val updateRunnable = Runnable {
        updateStepCountUI()
        updateRunnablePending = false
    }

    // Step data sync management
    private val SYNC_INTERVAL = 2 * 60 * 1000L  // Sync with Google Fit every 2 minutes
    private var lastSyncTime = 0L

    private var totalBalance: Float? = null

    private val withDrawSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.extras?.getString("withDrawSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        initialization()
        setUpData()
        setClickListener()

        // Add a small delay to allow UI initialization before checking permissions
        handler.postDelayed({
            checkPermissions()
        }, 300)
        setTextDecoration()
    }

    private fun initialization() {
        fitnessDataResponseModel = FitnessDataResponseModel()
        fitnessDataResponseModel?.steps = 0f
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
                startDataReading()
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

    private fun startDataReading() {
        Log.d(TAG, "Starting step data reading")

        // Reset step counters
        historyStepCount = 0f
        realtimeStepCount = 0f

        // Reset UI
        requireActivity().runOnUiThread {
            binding.roundSeekBar.progress = 0
            binding.textViewTotalSteps.text = String.format("%s\nTotal Steps", "0")
        }

        // Get historical step data first
        getTodayStepHistory()
    }

    private fun getTodayStepHistory() {
        Log.d(TAG, "Getting today's step history")

        // Try multiple methods to get today's steps
        val startTime = getStartOfDay()
        val endTime = System.currentTimeMillis()

        // Method 1: Aggregate steps (most reliable)
        val readRequest = DataReadRequest.Builder()
            .aggregate(DataType.TYPE_STEP_COUNT_DELTA, DataType.AGGREGATE_STEP_COUNT_DELTA)
            .bucketByTime(1, TimeUnit.DAYS).setTimeRange(startTime, endTime, TimeUnit.MILLISECONDS)
            .build()

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount()).readData(readRequest)
            .addOnSuccessListener { response ->
                Log.d(TAG, "Successfully loaded step history")
                processHistoricalData(response)

                // Start real-time tracking after history is loaded
                handler.postDelayed({
                    subscribeToRealTimeUpdates()
                }, 500)
            }.addOnFailureListener { e ->
                Log.e(TAG, "Failed to read aggregate history: ${e.localizedMessage}")

                // Fall back to daily total
                Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
                    .readDailyTotal(DataType.TYPE_STEP_COUNT_DELTA)
                    .addOnSuccessListener { dataSet ->
                        Log.d(TAG, "Successfully loaded daily total")
                        processStepDataSet(dataSet)

                        // Start real-time updates
                        handler.postDelayed({
                            subscribeToRealTimeUpdates()
                        }, 500)
                    }.addOnFailureListener { e2 ->
                        Log.e(TAG, "Failed to read daily total: ${e2.localizedMessage}")

                        // Start with zero steps and just use real-time updates
                        Log.d(TAG, "Starting with 0 steps and monitoring real-time changes")
                        historyStepCount = 0f
                        fitnessDataResponseModel?.steps = 0f
                        updateStepCountUI()

                        // Start real-time updates
                        subscribeToRealTimeUpdates()
                    }
            }
    }

    private fun subscribeToRealTimeUpdates() {
        Log.d(TAG, "Subscribing to real-time step updates")

        if (sensorRegistered) {
            Log.d(TAG, "Sensor already registered, skipping")
            return
        }

        // Subscribe to step count deltas
        Fitness.getRecordingClient(requireActivity(), getGoogleAccount())
            .subscribe(DataType.TYPE_STEP_COUNT_DELTA).addOnSuccessListener {
                Log.d(TAG, "Successfully subscribed to step count deltas")
                registerStepCountSensor()
            }.addOnFailureListener { e ->
                Log.e(TAG, "Failed to subscribe to step data: ${e.localizedMessage}")

                // Try again after a delay
                handler.postDelayed({
                    subscribeToRealTimeUpdates()
                }, 5000)
            }
    }

    private var sensorListener: OnDataPointListener? = null

    private fun registerStepCountSensor() {
        if (sensorRegistered) {
            // First unregister existing sensor to avoid duplicates
            try {
                if (sensorListener != null) {
                    Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
                        .remove(sensorListener!!).addOnCompleteListener {
                            Log.d(TAG, "Previous sensor listener unregistered")
                        }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error unregistering previous sensor: ${e.message}")
            }
        }

        // Reset real-time step counter
        realtimeStepCount = 0f
        lastSensorTimestamp = System.currentTimeMillis()

        // Create new sensor listener
        sensorListener = OnDataPointListener { dataPoint ->
            processRealTimeStepData(dataPoint)
        }

        // Register with more responsive settings
        Fitness.getSensorsClient(requireActivity(), getGoogleAccount()).add(
            SensorRequest.Builder().setDataType(DataType.TYPE_STEP_COUNT_DELTA)
                .setSamplingRate(1, TimeUnit.SECONDS)  // Get updates every second
                .setFastestRate(250, TimeUnit.MILLISECONDS)  // Accept up to 4 updates/second
                .setAccuracyMode(SensorRequest.ACCURACY_MODE_HIGH).build(), sensorListener!!
        ).addOnSuccessListener {
            Log.d(TAG, "Step sensor registered successfully")
            sensorRegistered = true

            // Start regular UI updates independent of sensor events
            startRegularUIUpdates()

            // Schedule periodic history syncs to avoid drift
            startPeriodicHistorySyncs()
        }.addOnFailureListener { e ->
            Log.e(TAG, "Failed to register step sensor: ${e.localizedMessage}")
            sensorRegistered = false

            // Try again after a delay
            handler.postDelayed({
                registerStepCountSensor()
            }, 5000)
        }
    }

    private fun processRealTimeStepData(dataPoint: DataPoint) {
        try {
            // Get step delta from the data point
            val stepDelta = dataPoint.getValue(Field.FIELD_STEPS).asInt().toFloat()

            // Only process if we got a positive step count
            if (stepDelta > 0) {
                // Get current time
                val currentTime = System.currentTimeMillis()

                // Add to our real-time step counter
                realtimeStepCount += stepDelta

                // Calculate total steps (history + real-time)
                val totalSteps = historyStepCount + realtimeStepCount
                fitnessDataResponseModel?.steps = totalSteps

                // Log step data
                Log.d(
                    TAG,
                    "Real-time step delta: $stepDelta, Total steps: $totalSteps " + "(History: $historyStepCount, Real-time: $realtimeStepCount)"
                )

                // Check if we need to sync with history to avoid drift
                val timeSinceLastSync = currentTime - lastSyncTime
                if (timeSinceLastSync > SYNC_INTERVAL || stepDelta > 100) {
                    syncWithHistory()
                }

                // Schedule UI update if not already pending
                if (!updateRunnablePending) {
                    updateRunnablePending = true
                    handler.postDelayed(updateRunnable, 100)
                }

                // Update last sensor timestamp
                lastSensorTimestamp = currentTime
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing step data point: ${e.message}")
        }
    }

    private fun startRegularUIUpdates() {
        // Update UI regularly regardless of sensor events
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (isAdded && !isDetached) {
                    updateStepCountUI()
                    handler.postDelayed(this, UI_UPDATE_INTERVAL)
                }
            }
        }, UI_UPDATE_INTERVAL)
    }

    private fun startPeriodicHistorySyncs() {
        // Sync with Google Fit history periodically to avoid drift
        handler.postDelayed(object : Runnable {
            override fun run() {
                if (isAdded && !isDetached) {
                    syncWithHistory()
                    handler.postDelayed(this, SYNC_INTERVAL)
                }
            }
        }, SYNC_INTERVAL)
    }

    private fun syncWithHistory() {
        // Only sync if we're not already syncing
        if (System.currentTimeMillis() - lastSyncTime < 30000) {
            return  // Avoid too frequent syncs
        }

        Log.d(TAG, "Syncing with Google Fit history")
        lastSyncTime = System.currentTimeMillis()

        // Get daily total from Google Fit
        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readDailyTotal(DataType.TYPE_STEP_COUNT_DELTA).addOnSuccessListener { dataSet ->
                var totalSteps = 0f

                for (dataPoint in dataSet.dataPoints) {
                    for (field in dataPoint.dataType.fields) {
                        if (field.name == Field.FIELD_STEPS.name) {
                            try {
                                totalSteps = dataPoint.getValue(field).asInt().toFloat()
                                Log.d(TAG, "History sync found $totalSteps steps")
                            } catch (e: Exception) {
                                Log.e(TAG, "Error processing history sync: ${e.message}")
                            }
                        }
                    }
                }

                // Update step counts if we got valid data
                if (totalSteps > 0) {
                    // Update history count and reset real-time count
                    historyStepCount = totalSteps
                    realtimeStepCount = 0f
                    fitnessDataResponseModel?.steps = historyStepCount

                    // Update UI
                    updateStepCountUI()

                    Log.d(TAG, "History sync complete, new base: $historyStepCount steps")
                }
            }.addOnFailureListener { e ->
                Log.e(TAG, "History sync failed: ${e.localizedMessage}")
            }
    }

    private fun updateStepCountUI() {
        if (!isAdded || isDetached) return

        try {
            val currentSteps = fitnessDataResponseModel?.steps ?: 0f

            // Only update if step count has changed significantly
            val diff = abs(currentSteps - lastTotalStepCount)
            if (diff >= 1f || lastTotalStepCount == 0f) {
                // Update step count text
                binding.textViewTotalSteps.text =
                    String.format("%d\nTotal Steps", currentSteps.toInt())

                // Update progress bar with appropriate animation
                binding.apply {
                    if (diff > 20 || lastTotalStepCount == 0f) {
                        // Big change or initial load, update quickly
                        roundSeekBar.progress = currentSteps.toLong()
                    } else {
                        // Small change, animate smoothly
                        val animator = ValueAnimator.ofInt(
                            lastTotalStepCount.toInt(), currentSteps.toInt()
                        )
                        animator.duration = 300  // Shorter animation for responsiveness
                        animator.interpolator = AccelerateDecelerateInterpolator()
                        animator.addUpdateListener { animation ->
                            val animatedValue = animation.animatedValue as Int
                            roundSeekBar.progress = animatedValue.toLong()
                        }
                        animator.start()
                    }
                }

                // Update last displayed value
                lastTotalStepCount = currentSteps
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating UI: ${e.message}", e)
        }
    }

    private fun processHistoricalData(response: DataReadResponse) {
        var totalSteps = 0f

        try {
            // Try to get steps from buckets first
            val buckets = response.buckets
            if (buckets != null && buckets.isNotEmpty()) {
                for (bucket in buckets) {
                    val stepsDataSet = bucket.getDataSet(DataType.AGGREGATE_STEP_COUNT_DELTA)
                    if (stepsDataSet != null) {
                        for (dataPoint in stepsDataSet.dataPoints) {
                            for (field in dataPoint.dataType.fields) {
                                if (field.name == Field.FIELD_STEPS.name) {
                                    val steps = dataPoint.getValue(field).asInt()
                                    totalSteps += steps
                                    Log.d(TAG, "Found $steps steps in history bucket")
                                }
                            }
                        }
                    }
                }
            } else {
                // Check datasets directly if no buckets
                for (dataSet in response.dataSets) {
                    for (dataPoint in dataSet.dataPoints) {
                        for (field in dataPoint.dataType.fields) {
                            if (field.name == Field.FIELD_STEPS.name) {
                                val steps = dataPoint.getValue(field).asInt()
                                totalSteps += steps
                                Log.d(TAG, "Found $steps steps in history dataset")
                            }
                        }
                    }
                }
            }

            // Update step counts if we found steps
            if (totalSteps > 0) {
                historyStepCount = totalSteps
                fitnessDataResponseModel?.steps = historyStepCount
                lastTotalStepCount = 0f  // Force UI update

                Log.d(TAG, "Historical step count set to $historyStepCount")

                // Update UI with historical data
                updateStepCountUI()

                // Update last sync time
                lastSyncTime = System.currentTimeMillis()
            } else {
                Log.d(TAG, "No steps found in historical data")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing historical data: ${e.message}", e)
        }
    }

    private fun processStepDataSet(dataSet: DataSet) {
        var totalSteps = 0f

        try {
            for (dataPoint in dataSet.dataPoints) {
                for (field in dataPoint.dataType.fields) {
                    if (field.name == Field.FIELD_STEPS.name) {
                        val steps = dataPoint.getValue(field).asInt()
                        totalSteps += steps
                        Log.d(TAG, "Found $steps steps in dataset")
                    }
                }
            }

            // Update step counts if we found steps
            if (totalSteps > 0) {
                historyStepCount = totalSteps
                fitnessDataResponseModel?.steps = historyStepCount
                lastTotalStepCount = 0f  // Force UI update

                Log.d(TAG, "Step count from dataset set to $historyStepCount")

                // Update UI with the data
                updateStepCountUI()

                // Update last sync time
                lastSyncTime = System.currentTimeMillis()
            } else {
                Log.d(TAG, "No steps found in dataset")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error processing step dataset: ${e.message}", e)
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

    private fun getGoogleAccount(): GoogleSignInAccount {
        return GoogleSignIn.getAccountForExtension(requireContext(), fitnessOptions!!)
    }

    override fun onSuccess(result: Any) {
        Log.d(TAG, "onSuccess called with: ${result.javaClass.simpleName}")

        when (result) {
            is DataSet -> {
                processStepDataSet(result)
            }

            is DataReadResponse -> {
                processHistoricalData(result)
            }

            else -> {
                Log.d(TAG, "Unhandled result type: ${result.javaClass.simpleName}")
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int, resultCode: Int, @Nullable data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            Log.d(TAG, "Google Fit permissions granted, starting data reading")
            startDataReading()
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

    // Make sure to clean up when fragment is destroyed
    override fun onDestroyView() {
        super.onDestroyView()

        // Remove all handler callbacks
        handler.removeCallbacksAndMessages(null)

        // Unregister sensor listener
        if (sensorRegistered && sensorListener != null) {
            try {
                Fitness.getSensorsClient(requireActivity(), getGoogleAccount())
                    .remove(sensorListener!!).addOnSuccessListener {
                        Log.d(TAG, "Sensor listener removed successfully")
                    }.addOnFailureListener { e ->
                        Log.e(TAG, "Failed to remove sensor listener: ${e.localizedMessage}")
                    }
                sensorRegistered = false
                sensorListener = null
            } catch (e: Exception) {
                Log.e(TAG, "Error unregistering sensor: ${e.message}")
            }
        }
    }

    // Permission callback methods
    override fun onPermissionsGranted(perms: List<String>) {
        if (perms.isNotEmpty() && perms.size == Permissions.LOCATION_PERMISSION.size) {
            checkGoogleFitPermission()
        }
    }

    override fun onPermissionsDenied(perms: List<String>) {
        if (perms.isNotEmpty()) {
            PermissionManager.requestPermissions(this, this, "", *Permissions.LOCATION_PERMISSION)
        }
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        CommonUtils.openSettingForPermission(requireActivity())
    }

    private fun setUpData() = with(binding) {
        textViewTotalSteps.text = String.format("%s", "0\nTotal Steps")
        textViewLevel.text = String.format("%s", "Bronze Level")
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewUserGreetings, textViewUserGreetings.text.toString()
        ).setTextColor(
            R.color.white, "Hello!"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Hello!"
        ).build()

        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Steps"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Steps"
        ).build()

        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Balance"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Balance"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Balance"
        ).build()
    }

    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            it.isSelected = !it.isSelected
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

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    override fun onResume() {
        super.onResume()
        callGetUserDetailsAPI()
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
                        totalBalance = it.earning?.toFloat()
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }
}
