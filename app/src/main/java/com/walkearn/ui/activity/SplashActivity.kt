package com.walkearn.ui.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.viewModels
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.walkearn.data.URLFactory
import com.walkearn.databinding.SplashActivityBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private val loginViewModel: LoginViewModel by viewModels()

    private lateinit var splashActivityBinding: SplashActivityBinding

    override fun findFragmentPlaceHolder(): Int {
        return 0
    }

    override fun createViewBinding(): View {
        splashActivityBinding = SplashActivityBinding.inflate(layoutInflater)
        return splashActivityBinding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseCrashlytics.getInstance().log("App started")
        FirebaseCrashlytics.getInstance().setCustomKey("UserID","WalkNEarn")
        try {
            // Your startup logic
        } catch (e: Exception) {
            Logger.logError("SplashStartupError", "Error during app start", e)
        }
        observeLiveData()
        callGetKeysAPI()
    }

    private fun callGetKeysAPI() {
        loginViewModel.getKeysList()
    }

    private fun observeLiveData() {
        loginViewModel.getKeysListLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        appSession.s3Credentials = it.awsKeys
                        appSession.googleKeys = it.googleKeys
                        Handler(Looper.getMainLooper()).postDelayed({
                            if (appSession.isLoggedIn == true) {
                                loadActivity(HomeActivity::class.java).byFinishingAll().start()
                            } else {
                                loadActivity(AuthActivity::class.java).byFinishingAll().start()
                            }
                        }, 2000)
                    }
                }

                else -> {
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }
}