package com.walkearn.ui.home

import PermissionManager
import android.Manifest
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity.RESULT_OK
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@AndroidEntryPoint
class NewHomeFragment : BaseFragment<HomeFragmentBinding>(), PermissionManager.PermissionListener {

    private val loginViewModel: LoginViewModel by viewModels()
    private val TAG = "NewHomeFragment"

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

    private val subscriptionSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                result.data?.extras?.getString("subscriptionSuccess")?.let {
                    showMessage(it)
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

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            Log.d(TAG, "Service connected")
            val binder = service as StepTrackingService.LocalBinder
            stepTrackingService = binder.getService()
            isServiceBound = true

            Handler(Looper.getMainLooper()).postDelayed({
                syncUIWithService()
                setupServiceCallbacks()
            }, 300)
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            Log.d(TAG, "Service disconnected")
            stepTrackingService = null
            isServiceBound = false
        }
    }

    private fun syncUIWithService() {
        stepTrackingService?.let { service ->
            val serviceSessionActive = service.isSessionActive()
            val serviceCurrentSteps = service.getCurrentStepCount() // current session steps
            val baseSteps = session.totalStepCountFromAPI ?: 0      // previous steps from API

            // Total steps = previous API steps + current session steps
            Log.e("+++++Base Step:", baseSteps.toString())
            Log.e("+++++CUFR:", serviceCurrentSteps.toString())
            session.sessionStepCount = (baseSteps + serviceCurrentSteps).toFloat()

            // Update Play/Pause button
            binding.imageViewPlayPause.isSelected = serviceSessionActive

            // Update SeekBar: immediately set progress if difference is large (e.g., after unlock)
            val diff = abs(session.sessionStepCount - lastDisplayedSteps)
            if (diff > 5f) {
                // Large jump detected (likely app resumed from lock)
                binding.roundSeekBar.progress = session.sessionStepCount.toLong()
                lastDisplayedSteps = session.sessionStepCount
            } else {
                // Animate smoothly for normal step updates
                updateStepCountUISmooth()
            }

            Log.e("+++++SESSION TOTAL:", session.sessionStepCount.toString())
        }
    }


    private fun setupServiceCallbacks() {
        if (isAdded && !isDetached) {
            Log.e("++++SERVICE:", "IF")
            stepTrackingService?.setStepUpdateCallback { currentSessionSteps ->
                handler.post {
                    val baseSteps = session.totalStepCountFromAPI ?: 0
                    // Append current session steps to API base steps
                    session.sessionStepCount = baseSteps + currentSessionSteps
                    updateStepCountUISmooth()

                    Log.e("+++Current Session Steps:", currentSessionSteps.toString())
                    Log.e("+++Total Steps:", session.sessionStepCount.toString())

                    if (session.sessionStepCount >= sessionStepLimit) {
                        // Stop session when daily goal reached
                        stepTrackingService?.stopSession()
                        stopAndDisconnectService()
                        binding.imageViewPlayPause.isSelected = false

                        Toast.makeText(
                            requireContext(),
                            "Congratulations! You reached $sessionStepLimit steps!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            stepTrackingService?.setApiCallback {
                handler.post {
                    callAddStepToAPI()
                }
            }
        }
    }


    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding = HomeFragmentBinding.inflate(inflater, container, attachToRoot)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun bindData() {
        checkAndResetDailySession()
        setClickListener()
        updateStepCountUI()
        checkAndConnectToExistingService()
    }

    override fun setUpToolbar() {}

    @RequiresApi(Build.VERSION_CODES.O)
    private fun checkAndConnectToExistingService() {
        val serviceIntent = Intent(requireContext(), StepTrackingService::class.java)
        try {
            val bindResult = requireContext().bindService(serviceIntent, serviceConnection, 0)
            if (bindResult) Log.d(TAG, "Successfully bound to existing service")
            else binding.imageViewPlayPause.isSelected = false
        } catch (e: Exception) {
            Log.e(TAG, "Error binding service: ${e.message}")
            binding.imageViewPlayPause.isSelected = false
        }
    }

    private fun checkAndResetDailySession() {
        val lastSessionDate = session.lastSessionDate
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        if (lastSessionDate != today) {
            session.sessionStepCount = 0f
            session.lastSessionDate = today
            Log.d(TAG, "New day detected. Session reset.")
        }
    }

    // ✅ NEW Permission Check (no Google Fit)
    private fun checkActivityRecognitionPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(
                    requireContext(), Manifest.permission.ACTIVITY_RECOGNITION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    requireActivity(), arrayOf(Manifest.permission.ACTIVITY_RECOGNITION), 1001
                )
            } else {
                connectToService()
            }
        } else {
            connectToService()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            if (session.sessionStepCount.toInt().toString() == "200") {
                val stepCountCompletedBottomSheet = StepCountCompletedBottomSheet()
                stepCountCompletedBottomSheet.show(
                    childFragmentManager, stepCountCompletedBottomSheet.tag
                )
            } else {
                handlePlayPauseClick()
            }
            //handlePlayPauseClick()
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
            navigator.loadActivity(
                IsolatedActivity::class.java,
                MySubscriptionsBottomSheet::class.java
            ).start()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun handlePlayPauseClick() {
        val isCurrentlyActive = stepTrackingService?.isSessionActive() ?: false
        if (isCurrentlyActive) {
            stepTrackingService?.stopSession()
            stopAndDisconnectService()
            binding.imageViewPlayPause.isSelected = false
            Log.d(TAG, "Session and service stopped by user")
            Log.e("++++++Currently: ","Yes")
            //callAddStepToAPI()
        }
        else {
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
            Toast.makeText(requireContext(), "Step service not ready", Toast.LENGTH_SHORT).show()
            return
        }

        val base = session.totalStepCountFromAPI ?: 0
        val limit = sessionStepLimit.toInt()
        val started = stepTrackingService?.startSession(base, limit) ?: false

        if (started) {
            binding.imageViewPlayPause.isSelected = true
            Log.d(TAG, "Session started with base=$base limit=$limit")
        } else {
            Log.w(TAG, "Failed to start session")
            stopAndDisconnectService()
        }
    }


    @RequiresApi(Build.VERSION_CODES.O)
    private fun connectToService() {
        if (!isServiceBound) {
            val intent = Intent(requireContext(), StepTrackingService::class.java)
            requireActivity().startForegroundService(intent)
            requireContext().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
            Log.d(TAG, "Starting and connecting to step tracking service")
        }
    }

    private fun stopAndDisconnectService() {
        if (isServiceBound) {
            try {
                requireContext().unbindService(serviceConnection)
                isServiceBound = false
                stepTrackingService = null
                Log.d(TAG, "Unbound from service")
            } catch (e: Exception) {
                Log.e(TAG, "Error unbinding: ${e.message}")
            }
        }

        try {
            val intent = Intent(requireContext(), StepTrackingService::class.java)
            requireContext().stopService(intent)
            Log.d(TAG, "Service stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping: ${e.message}")
        }
    }

    private fun updateStepCountUISmooth() {
        val displaySteps = session.sessionStepCount.coerceAtMost(sessionStepLimit)

        // Cancel any ongoing animation
        stepAnimator?.cancel()

        val diff = abs(displaySteps - lastDisplayedSteps)

        // Adjust animation duration based on difference
        val duration = when {
            diff < 5f -> 200L                   // small update
            diff < 50f -> 500L                  // medium jump
            else -> 1000L                       // large jump (e.g., after lock)
        }

        stepAnimator = ValueAnimator.ofFloat(lastDisplayedSteps, displaySteps).apply {
            this.duration = duration
            interpolator = DecelerateInterpolator()

            addUpdateListener { animation ->
                binding.roundSeekBar.progress = (animation.animatedValue as Float).toLong()
            }

            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    binding.roundSeekBar.progress = displaySteps.toLong()
                    lastDisplayedSteps = displaySteps
                    stepAnimator = null
                }

                override fun onAnimationCancel(animation: Animator) {
                    binding.roundSeekBar.progress = displaySteps.toLong()
                    lastDisplayedSteps = displaySteps
                    stepAnimator = null
                }
            })

            start()
        }
    }


    private fun updateStepCountUI() {
        val displaySteps = session.sessionStepCount.coerceAtMost(sessionStepLimit)
        val remainingSteps = (sessionStepLimit - displaySteps).toInt()

        binding.roundSeekBar.progress = displaySteps.toLong()
        lastDisplayedSteps = displaySteps

        val statusText = when {
            displaySteps >= sessionStepLimit -> "Daily Goal Completed!"
            stepTrackingService?.isSessionActive() == true -> "Counting... ($remainingSteps left)"
            displaySteps > 0 -> "Paused at ${displaySteps.toInt()} steps"
            else -> "Tap to start counting steps"
        }

        Log.d(TAG, statusText)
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

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")

        checkAndResetDailySession()

        if (!isServiceBound) {
            //connectToService()
            Handler(Looper.getMainLooper()).postDelayed({
                if (isServiceBound && stepTrackingService != null) {
                    syncUIWithService()
                }
            }, 500)
        } else {
            syncUIWithService()
        }

        callGetUserDetailsAPI()
        Handler(Looper.getMainLooper()).postDelayed({
            checkActivityRecognitionPermission()
        }, 500)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        stepAnimator?.cancel()
        stepAnimator = null

        if (isServiceBound && stepTrackingService?.isSessionActive() != true) {
            stopAndDisconnectService()
        } else if (isServiceBound) {
            requireContext().unbindService(serviceConnection)
            isServiceBound = false
        }
    }

    override fun onPermissionsGranted(perms: List<String>) {
        Log.d(TAG, "Permissions granted: $perms")

        if (perms.contains(Manifest.permission.ACTIVITY_RECOGNITION)) {
            // Start or prepare step tracking now that we have permission
            Toast.makeText(
                requireContext(),
                "Permission granted. You can start step tracking now.",
                Toast.LENGTH_SHORT
            ).show()

            // Optionally start session automatically
            stepTrackingService?.startSession()
        }
    }

    override fun onPermissionsDenied(perms: List<String>) {
        Log.w(TAG, "Permissions denied: $perms")

        Toast.makeText(
            requireContext(),
            "Permission denied. Step counting won't work without it.",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onPermissionNeverAsked(perms: List<String>) {
        Log.w(TAG, "Permission permanently denied: $perms")

        Toast.makeText(
            requireContext(),
            "Permission permanently denied. Please enable it manually in Settings.",
            Toast.LENGTH_LONG
        ).show()

        // Optional: open app settings
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", requireContext().packageName, null)
        )
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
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

    private fun callGetUserDetailsAPI() {
        loginViewModel.getUserDetails()
    }

    private fun callGetTotalStepEarnAPI() {
        loginViewModel.getTotalStepEarn()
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

    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called - syncing steps if session paused")

        // If service is bound and session is not active, sync steps
        if (isServiceBound && stepTrackingService?.isSessionActive() != true) {
            callAddStepToAPI()
        }
    }
}