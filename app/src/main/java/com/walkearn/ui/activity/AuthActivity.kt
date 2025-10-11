package com.walkearn.ui.activity

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.install.model.ActivityResult
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.khat.utils.PermissionUtilNew
import com.walkearn.R
import com.walkearn.databinding.AuthAcitivtyBinding
import com.walkearn.ui.auth.fragment.AuthTutorialFragment
import com.walkearn.ui.base.BaseActivity
import com.walkearn.utils.DialogUtils.showEnableNotificationDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : BaseActivity() {

    private lateinit var authAcitivtyBinding: AuthAcitivtyBinding

    private lateinit var permissionUtil: PermissionUtilNew

    companion object {
        const val APP_UPDATE_CODE = 100
    }

    private var appUpdateManager: AppUpdateManager? = null

    override fun findFragmentPlaceHolder(): Int {
        return R.id.placeHolder
    }

    override fun createViewBinding(): View {
        authAcitivtyBinding = AuthAcitivtyBinding.inflate(layoutInflater)
        return authAcitivtyBinding.root
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        permissionUtil = PermissionUtilNew(this)
        try {
            // Your startup logic
        } catch (e: Exception) {
            Logger.logError("AuthStartupError", "Error during app start", e)
        }
        getNotificationPermission()
        setUpToolbar()
        load(AuthTutorialFragment::class.java).replace(false)
        checkForUpdates()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun getNotificationPermission() {
        permissionUtil.apply {
            requestPermissions(
                android.Manifest.permission.POST_NOTIFICATIONS
            )

            setOnPermissionGrantedListener {

            }

            setOnPermissionDeniedListener {
                showEnableNotificationDialog({
                    openNotificationSettings()
                }, {
                    showToast(getString(R.string.label_please_enable_notification_permission_to_receive_notifications))
                })
            }

            setOnPermissionDeniedForeverListener {
                showEnableNotificationDialog({
                    openNotificationSettings()
                }, {
                    showToast(getString(R.string.label_please_enable_notification_permission_to_receive_notifications))
                })
            }
        }
    }

    private fun openNotificationSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        intent.data = Uri.fromParts("package", packageName, null)
        startActivity(intent)
    }


    private fun setUpToolbar() = with(authAcitivtyBinding) {
        setToolbar(customToolbar)
        showToolbar(false)
    }

    private fun checkForUpdates() {
        appUpdateManager?.appUpdateInfo?.addOnSuccessListener { result ->
            if (result.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && result.isUpdateTypeAllowed(
                    AppUpdateType.IMMEDIATE
                )
            ) {
                appUpdateManager?.startUpdateFlowForResult(
                    result, AppUpdateType.IMMEDIATE, this@AuthActivity, APP_UPDATE_CODE
                )
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (requestCode == APP_UPDATE_CODE) {
            when (resultCode) {
                RESULT_OK -> {
                    appUpdateManager?.completeUpdate()
                }

                Activity.RESULT_CANCELED -> {
                    Toast.makeText(
                        applicationContext,
                        "Unable to update the app. Please try again",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                ActivityResult.RESULT_IN_APP_UPDATE_FAILED -> {
                    Toast.makeText(
                        applicationContext,
                        "Please update the application from PlayStore",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        super.onActivityResult(requestCode, resultCode, data)
    }
}