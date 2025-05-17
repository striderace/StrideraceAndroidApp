package com.walkearn.ui.home

import CommonUtils
import PermissionManager
import Permissions
import android.app.Activity.RESULT_OK
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.fitness.Fitness
import com.google.android.gms.fitness.FitnessOptions
import com.google.android.gms.fitness.data.DataSet
import com.google.android.gms.fitness.data.DataType
import com.google.android.gms.fitness.data.Field
import com.google.android.gms.fitness.request.DataReadRequest
import com.google.android.gms.fitness.request.OnDataPointListener
import com.google.android.gms.fitness.request.SensorRequest
import com.google.android.gms.fitness.result.DataReadResponse
import com.google.android.gms.tasks.OnSuccessListener
import com.walkearn.R
import com.walkearn.data.pojo.FitnessDataResponseModel
import com.walkearn.databinding.HomeFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.SubscriptionFragment
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.textdecorator.TextDecorator
import java.text.DecimalFormat
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.annotation.Nullable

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
        /*Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readDailyTotal(DataType.TYPE_DISTANCE_DELTA)
            .addOnSuccessListener(this)*/
    }

    private fun requestForHistory() {
        val cal: Calendar = Calendar.getInstance()
        cal.setTime(Date())
        val endTime: Long = cal.getTimeInMillis()

        cal.set(2021, 2, 5)
        cal.set(Calendar.HOUR_OF_DAY, 0) //so it get all day and not the current hour
        cal.set(Calendar.MINUTE, 0) //so it get all day and not the current minute
        cal.set(Calendar.SECOND, 0) //so it get all day and not the current second
        val startTime: Long = cal.getTimeInMillis()


        val readRequest = DataReadRequest.Builder()
            .aggregate(DataType.TYPE_STEP_COUNT_DELTA)
            .aggregate(DataType.AGGREGATE_STEP_COUNT_DELTA)
            //.aggregate(DataType.TYPE_DISTANCE_DELTA)
            //.aggregate(DataType.AGGREGATE_DISTANCE_DELTA)
            .build()

        Fitness.getHistoryClient(requireActivity(), getGoogleAccount())
            .readData(readRequest)
            .addOnSuccessListener(this)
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

               /* val distanceDataSet = bucket.getDataSet(DataType.TYPE_DISTANCE_DELTA)
                if (distanceDataSet != null) {
                    getDataFromDataReadResponse(distanceDataSet)
                }*/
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
                } /*else if (field.name == Field.FIELD_DISTANCE.name) {
                    fitnessDataResponseModel!!.distance = (fitnessDataResponseModel!!.distance ?: 0f) + value
                }*/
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
                    }/* else if (field.name == Field.FIELD_DISTANCE.name) {
                        // Distance should be a float
                        val distance = fieldValue.asFloat()
                        fitnessDataResponseModel!!.distance = distance
                        Log.d(TAG, "History distance: $distance")
                    }*/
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
}