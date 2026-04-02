package com.walkearn.ui.activity

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.activity.viewModels
import com.walkearn.data.URLFactory
import com.walkearn.databinding.SplashActivityBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseActivity
import androidx.core.net.toUri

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
        observeLiveData()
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
                        /*Handler(Looper.getMainLooper()).postDelayed({
                            if (appSession.isLoggedIn == true) {
                                loadActivity(HomeActivity::class.java).byFinishingAll().start()
                            } else {
                                loadActivity(AuthActivity::class.java).byFinishingAll().start()
                            }
                        }, 2000)*/
                        val currentVersionCode = getCurrentAppVersionCode()
                        val apiVersionCode = it.googleKeys?.versionCode ?: 1

                        if (currentVersionCode < apiVersionCode) {
                            showUpdateDialog()
                        } else {
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (appSession.isLoggedIn == true) {
                                    loadActivity(HomeActivity::class.java).byFinishingAll().start()
                                } else {
                                    loadActivity(AuthActivity::class.java).byFinishingAll().start()
                                }
                            }, 2000)
                        }
                    }
                }

                else -> {
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }

    private fun getCurrentAppVersionCode(): Int {
        val packageManager = packageManager
        val packageName = packageName
        return try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            packageInfo.versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            0
        }
    }

    private fun showUpdateDialog() {
        AlertDialog.Builder(this).setTitle("Update Required")
            .setMessage("A new version of the app is available. Please update to the latest version.")
            .setCancelable(false).setPositiveButton("Update") { dialog, _ ->
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    "https://striderace.com/".toUri()
                )
                startActivity(intent)
                dialog.dismiss()
            }.setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                finishAffinity()
            }.show()
    }

    override fun onResume() {
        super.onResume()
        callGetKeysAPI()
    }
}