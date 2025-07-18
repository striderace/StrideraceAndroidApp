package com.walkearn.ui.activity

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.annotation.RequiresApi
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

}