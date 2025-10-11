package com.walkearn.ui.home

import CommonUtils
import PermissionManager
import Permissions
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.app.Activity.RESULT_OK
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.fragment.app.viewModels
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.fitness.FitnessOptions
import com.google.android.gms.fitness.data.DataType
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.FitnessDataResponseModel
import com.walkearn.data.pojo.request.AddStepRequest
import com.walkearn.databinding.HomeFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.SubscriptionFragment
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.MySubscriptionsBottomSheet
import com.walkearn.ui.bottomsheet.StepCountCompletedBottomSheet
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.extension.show
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.annotation.Nullable
import kotlin.math.abs

@AndroidEntryPoint
class NewHomeFragment : BaseFragment<HomeFragmentBinding>(), PermissionManager.PermissionListener {

    private val loginViewModel: LoginViewModel by viewModels()
    private val TAG = "HomeFragment"

    // Google Fit
    private var fitnessOptions: FitnessOptions? = null
    private val GOOGLE_FIT_PERMISSIONS_REQUEST_CODE = 1

    // Service connection
    private var stepTrackingService: StepTrackingService? = null
    private var isServiceBound = false

    // UI update
    private val handler = Handler(Looper.getMainLooper())
    private var lastDisplayedSteps = 0f
    private var stepAnimator: ValueAnimator? = null
    private val sessionStepLimit = 200f

    // Data
    private var totalBalance: Float? = null
    private var totalWithDraw: Float? = null
    private var fitnessDataResponseModel: FitnessDataResponseModel? = null

    private val subscriptionSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("subscriptionSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            Log.d(TAG, "Service connected")
            val binder = service as StepTrackingService.LocalBinder
            stepTrackingService = binder.getService()
            isServiceBound = true

            // Initialize fitness if available
            if (fitnessOptions != null) {
                stepTrackingService?.initializeFitness(fitnessOptions!!, getGoogleAccount())
            }

            syncUIWithService()
            // Sync UI with service state
            //if (isAdded && !isDetached){


            // }

            // Set up callbacks
            setupServiceCallbacks()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d(TAG, "Service disconnected")
            stepTrackingService = null
            isServiceBound = false
            // Don't change global state here - let service handle its own lifecycle
        }
    }

    private fun syncUIWithService() {
        stepTrackingService?.let { service ->
            val serviceSessionActive = service.isSessionActive()
            val currentServiceSteps = service.getCurrentStepCount()

            // Update session with service data
            session.sessionStepCount = currentServiceSteps

            // Update UI state based on service state
            binding.imageViewPlayPause.isSelected = serviceSessionActive
            updateStepCountUI()

            Log.d(
                TAG,
                "UI synced with service - session active: $serviceSessionActive, steps: $currentServiceSteps"
            )
        }
    }

    private fun setupServiceCallbacks() {
        if (isAdded && !isDetached) {
            stepTrackingService?.setStepUpdateCallback { currentSteps ->
                if (isAdded && !isDetached) {
                    handler.post {
                        session.sessionStepCount = currentSteps
                        updateStepCountUISmooth()

                        Log.e("+++Current Steps: ",currentSteps.toString())
                        Log.e("+++Session Steps: ",sessionStepLimit.toString())

                        if (currentSteps == sessionStepLimit) {
                            // Stop session and service when limit reached
                            stepTrackingService?.stopSession()
                            stopAndDisconnectService()
                            binding.imageViewPlayPause.isSelected = false

                            //callAddStepToAPI()

                            Toast.makeText(
                                requireContext(),
                                "Congratulations! You reached 200 steps!",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
            }
        }


        stepTrackingService?.setApiCallback {
            if (isAdded && !isDetached) {
                handler.post {
                    callAddStepToAPI()
                }
            }
        }
    }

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

    private fun observeLiveData() {
        loginViewModel.getUserDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        session.user = it
                        session.userSession = it.token.toString()
                        binding.textViewUserGreetings.text =
                            String.format("Hello! %s", it.fullname?.split(" ")?.get(0) ?: "")
                        binding.textViewLevel.text = it.subscriptionName.toString().ifEmpty {
                            String.format(
                                "%s", "Subscription Pending"
                            )
                        }
                        if (session.user?.subscriptionName.isNullOrEmpty()
                                .not()
                        ) binding.layoutViewSubscription.show() else binding.layoutViewSubscription.hide()
                        TextDecorator.decorate(
                            binding.textViewUserGreetings,
                            binding.textViewUserGreetings.text.toString()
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
                    binding.textViewLevel.text = String.format(
                        "%s", "Subscription Pending"
                    )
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
                            String.format("%s", "${it.totalStep}\nToday's Step")
                        session.sessionStepCount = it.totalStep?.toFloat() ?: 0F
                        session.totalStepCountFromAPI = it.totalStep?.toInt() ?: 0
                        setTextDecoration()
                        totalBalance = it.earning?.toFloat()
                        totalWithDraw = it.totalWithdraw?.toFloat()

                        val currentSteps = session.sessionStepCount.toInt()
                        binding.roundSeekBar.progress = currentSteps.toLong()
                        lastDisplayedSteps = currentSteps.toFloat()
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
                    if (session.sessionStepCount >= sessionStepLimit) {
                        session.sessionStepCount = 0f
                        session.lastSessionDate = getCurrentDate()
                        updateStepCountUI()
                    }
                }

                URLFactory.StatusCode.CODE_NO_DATA -> {
                    showMessage(responseBody.message)
                }

                else -> {
                    hideLoader()
                    callGetTotalStepEarnAPI()
                    //showErrorMessage(responseBody.message)
                }
            }
        })
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(inflater, container, attachToRoot)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun bindData() {
        fitnessDataResponseModel = FitnessDataResponseModel()
        setTextDecoration()
        checkAndResetDailySession()
        setClickListener()
        updateStepCountUI()
        checkAndConnectToExistingService()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun checkAndConnectToExistingService() {
        // Check if the service is already running
        val serviceIntent = Intent(requireContext(), StepTrackingService::class.java)
        try {
            // Try to bind to existing service
            val bindResult = requireContext().bindService(serviceIntent, serviceConnection, 0)
            if (bindResult) {
                Log.d(TAG, "Successfully bound to existing service")
            } else {
                Log.d(TAG, "No existing service found")
                // Set initial UI state when no service is running
                binding.imageViewPlayPause.isSelected = false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error trying to bind to existing service: ${e.message}")
            binding.imageViewPlayPause.isSelected = false
        }
    }

    private fun setUpData() = with(binding) {
        val currentSteps = session.sessionStepCount.toInt()
        roundSeekBar.progress = currentSteps.toLong()
        lastDisplayedSteps = currentSteps.toFloat()
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Today's Step"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Today's Step"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Today's Step"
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
        val lastSessionDate = session.lastSessionDate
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
        if (fitnessOptions == null) {
            fitnessOptions = FitnessOptions.builder()
                .addDataType(DataType.TYPE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
                .addDataType(DataType.TYPE_STEP_COUNT_CUMULATIVE, FitnessOptions.ACCESS_READ)
                .addDataType(DataType.AGGREGATE_STEP_COUNT_DELTA, FitnessOptions.ACCESS_READ)
                .build()
        }

        try {
            val account: GoogleSignInAccount = getGoogleAccount()

            if (!GoogleSignIn.hasPermissions(account, fitnessOptions!!)) {
                GoogleSignIn.requestPermissions(
                    this, GOOGLE_FIT_PERMISSIONS_REQUEST_CODE, account, fitnessOptions!!
                )
            } else {
                // Initialize service with fitness options if connected
                if (isServiceBound && stepTrackingService != null) {
                    stepTrackingService?.initializeFitness(fitnessOptions!!, account)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking Google Fit permissions: ${e.message}")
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

    override fun onActivityResult(requestCode: Int, resultCode: Int, @Nullable data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && requestCode == GOOGLE_FIT_PERMISSIONS_REQUEST_CODE) {
            Log.d(TAG, "Google Fit permissions granted")
            if (isServiceBound && stepTrackingService != null && fitnessOptions != null) {
                stepTrackingService?.initializeFitness(fitnessOptions!!, getGoogleAccount())
            }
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

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            //callGetUserDetailsAPI()
            if (session.sessionStepCount.toInt().toString() == "200") {
                val stepCountCompletedBottomSheet = StepCountCompletedBottomSheet()
                stepCountCompletedBottomSheet.show(
                    childFragmentManager, stepCountCompletedBottomSheet.tag
                )
            } else {
                handlePlayPauseClick()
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
                ).forResult(subscriptionSuccessResult).start()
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
                        totalWithdrawCoin = totalWithDraw ?: 0F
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

        layoutViewSubscription.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, MySubscriptionsBottomSheet::class.java)
                .start()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun handlePlayPauseClick() {
        val isCurrentlyActive = stepTrackingService?.isSessionActive() ?: false

        if (isCurrentlyActive) {
            // Stop session and service
            stepTrackingService?.stopSession()
            stopAndDisconnectService()
            binding.imageViewPlayPause.isSelected = false
            Log.d(TAG, "Session and service stopped by user")
            Log.e("++++++Currently: ","Yes")
            callAddStepToAPI()
        } else {
            // Start service and session
            if (!isServiceBound) {
                connectToService()
                // Wait for service connection before starting session
                Handler(Looper.getMainLooper()).postDelayed({
                    startSessionAfterConnection()
                }, 500)
            } else {
                startSessionAfterConnection()
            }
        }
    }

    private fun startSessionAfterConnection() {
        if (!isServiceBound || stepTrackingService == null) {
            Log.w(TAG, "Service not ready")
            Toast.makeText(
                requireContext(), "Step tracking service is not ready", Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (!stepTrackingService!!.isReadyToStart()) {
            Log.w(TAG, "Service not ready to start - fitness not initialized")
            Toast.makeText(
                requireContext(), "Please wait for fitness initialization", Toast.LENGTH_SHORT
            ).show()
            return
        }

        val started = stepTrackingService?.startSession() ?: false
        if (started) {
            binding.imageViewPlayPause.isSelected = true
            Log.d(TAG, "Session started by user")
        } else {
            Log.w(TAG, "Failed to start session")
            stopAndDisconnectService()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun connectToService() {
        if (!isServiceBound) {
            val intent = Intent(requireContext(), StepTrackingService::class.java)
            // Start as foreground service
            requireActivity().startForegroundService(intent)
            requireContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
            Log.d(TAG, "Starting and connecting to step tracking service")
        }
    }

    private fun stopAndDisconnectService() {
        if (isServiceBound) {
            try {
                // Unbind from service
                requireContext().unbindService(serviceConnection)
                isServiceBound = false
                stepTrackingService = null
                Log.d(TAG, "Unbound from service")
            } catch (e: Exception) {
                Log.e(TAG, "Error unbinding from service: ${e.message}")
            }
        }

        // Stop the service completely
        try {
            val intent = Intent(requireContext(), StepTrackingService::class.java)
            requireContext().stopService(intent)
            Log.d(TAG, "Service stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping service: ${e.message}")
        }
    }

    private fun disconnectFromService() {
        if (isServiceBound) {
            try {
                // Only unbind, don't stop the service - let it continue running
                requireContext().unbindService(serviceConnection)
                isServiceBound = false
                stepTrackingService = null
                Log.d(TAG, "Disconnected from service (service continues running)")
            } catch (e: Exception) {
                Log.e(TAG, "Error disconnecting from service: ${e.message}")
            }
        }
    }

    private fun callGetUserDetailsAPI() {
        loginViewModel.getUserDetails()
    }

    private fun callGetTotalStepEarnAPI() {
        loginViewModel.getTotalStepEarn()
    }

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
            loginViewModel.addSteps(AddStepRequest(total_step = stepsToSync.toString()))
        } else {
            Log.d(TAG, "No new steps to sync")
        }
    }

    private fun updateStepCountUISmooth() {
        if (!isAdded || isDetached) return

        //  if (isVisible){
        val displaySteps = session.sessionStepCount.coerceAtMost(sessionStepLimit)

        // Cancel any existing animation
        stepAnimator?.cancel()

        val diff = abs(displaySteps - lastDisplayedSteps)
        if (diff >= 0.1f) {
            stepAnimator = ValueAnimator.ofFloat(lastDisplayedSteps, displaySteps)
            stepAnimator?.duration = 200
            stepAnimator?.interpolator = DecelerateInterpolator()

            stepAnimator?.addUpdateListener { animation ->
                if (isAdded && !isDetached) {
                    val animatedValue = animation.animatedValue as Float
                    binding.roundSeekBar.progress = animatedValue.toLong()
                }
            }

            stepAnimator?.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (isAdded && !isDetached) {
                        if (binding != null) binding.roundSeekBar.progress = displaySteps.toLong()
                    }
                    lastDisplayedSteps = displaySteps
                    stepAnimator = null
                }

                override fun onAnimationCancel(animation: Animator) {
                    if (isAdded && !isDetached) {
                        binding.roundSeekBar.progress = displaySteps.toLong()
                    }
                    lastDisplayedSteps = displaySteps
                    stepAnimator = null
                }
            })

            stepAnimator?.start()
        } else {
            binding.roundSeekBar.progress = displaySteps.toLong()
            lastDisplayedSteps = displaySteps
        }
        //  }
    }

    private fun updateStepCountUI() {
        if (!isAdded || isDetached) return

        stepAnimator?.cancel()
        stepAnimator = null

        val displaySteps = session.sessionStepCount.coerceAtMost(sessionStepLimit)
        val remainingSteps = (sessionStepLimit - displaySteps).toInt()

        binding.roundSeekBar.progress = displaySteps.toLong()
        lastDisplayedSteps = displaySteps

        val statusText = when {
            displaySteps >= sessionStepLimit -> "Daily Goal Completed!"
            stepTrackingService?.isSessionActive() == true -> "Counting... ($remainingSteps steps remaining)"
            displaySteps > 0 -> "Paused at ${displaySteps.toInt()} steps"
            else -> "Tap to start counting steps"
        }

        Log.d(TAG, "Status: $statusText")
    }

    override fun onPermissionsGranted(perms: List<String>) {
        Log.d(TAG, "Permissions granted: ${perms.joinToString()}")
        checkGoogleFitPermission()
    }

    override fun onPermissionsDenied(perms: List<String>) {
        Log.d(TAG, "Permissions denied: ${perms.joinToString()}")
        Toast.makeText(
            requireContext(), "Location permission is required for step tracking", Toast.LENGTH_LONG
        ).show()
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        Log.d(TAG, "Permissions never asked: ${perms.joinToString()}")
        CommonUtils.openSettingForPermission(requireActivity())
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
        checkAndResetDailySession()

        // Only sync UI if service is currently bound
        if (isServiceBound && stepTrackingService != null) {
            syncUIWithService()
        }

        updateStepCountUI()
        callGetUserDetailsAPI()
        Handler(Looper.getMainLooper()).postDelayed({
            checkPermissions()
        }, 500)
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView called")

        // Cancel animation immediately to prevent null pointer exceptions
        CoroutineScope(Dispatchers.Main).launch {
            stepAnimator?.cancel()
            stepAnimator = null
        }

        // If service is bound but session is not active, stop the service
        if (isServiceBound && stepTrackingService?.isSessionActive() != true) {
            stopAndDisconnectService()
        } else if (isServiceBound) {
            // If session is active, just disconnect but keep service running
            disconnectFromService()
        }
    }
}