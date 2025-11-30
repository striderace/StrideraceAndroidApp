package com.walkearn.ui.bottomsheet

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.databinding.SuccessDialogBinding
import com.walkearn.ui.activity.AuthActivity
import com.walkearn.ui.activity.HomeActivity
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.LoginFragment
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseDialogFragment
import com.walkearn.ui.home.VerifyIdentityFragment
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.extension.show
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SuccessBottomSheet(onKycSuccess: (message: String) -> Unit) :
    BaseDialogFragment<SuccessDialogBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private val kycSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("kycSuccess")?.let {
                    onKycSuccess.invoke(it)
                    dismiss()
                }
            }
        }

    var bundle = Bundle()
    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): SuccessDialogBinding {
        return SuccessDialogBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        bundle = requireArguments()
        isCancelable = false
        setUpData()
        setUpClickListener()
    }

    private fun setUpData() = with(binding) {
        when {
            bundle.getBoolean("isSignUp") -> {
                buttonCancel.hide()
                textViewSuccess.text = "You're In!"
                textViewDetails.text = "Your account has been successfully created."
                buttonBackToLogin.text = "Explore App"
            }

            bundle.getBoolean("isForWithdraw") || bundle.getBoolean("isFromProfileKyc") -> {
                buttonCancel.show()
                imageViewSuccess.loadImageFromServerAny(R.drawable.ic_star)
                textViewSuccess.text = "Withdraw the Coin?"
                buttonBackToLogin.text = "Complete KYC"
                textViewDetails.text =
                    "Before you can withdraw coins, please ensure you have completed the KYC process and provided your bank details. Withdrawals will only be processed once your identity is verified."
            }

            bundle.getBoolean("isRequestSentForWithdraw") -> {
                buttonCancel.hide()
                imageViewSuccess.loadImageFromServerAny(R.drawable.image_confirmed)
                textViewSuccess.text = "Request Sent!"
                buttonBackToLogin.text = "Ok"
                textViewDetails.text =
                    "Your withdrawal request is in. We’ll handle it and send the amount to your bank shortly."
            }

            bundle.getBoolean("isForDeleteAccount") -> {
                buttonCancel.show()
                imageViewSuccess.loadImageFromServerAny(R.drawable.image_app_logo)
                textViewSuccess.text = "Delete Account!"
                buttonBackToLogin.text = "Yes, Delete"
                buttonCancel.text = "No, Thanks"
                textViewDetails.text = "Are you sure want to delete your account?"
            }

            bundle.getBoolean("isForLogout") -> {
                buttonCancel.show()
                imageViewSuccess.loadImageFromServerAny(R.drawable.image_app_logo)
                textViewSuccess.text = "Logout Account!"
                buttonBackToLogin.text = "Yes, Logout"
                buttonCancel.text = "No, Thanks"
                textViewDetails.text = "Are you sure want to Logout your account?"
            }
        }
    }

    private fun setUpClickListener() = with(binding) {
        buttonBackToLogin.setOnClickListener {
            when {
                bundle.getBoolean("isForWithdraw") -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, VerifyIdentityFragment::class.java
                    ).forResult(kycSuccessResult).start()
                    dismiss()
                }

                bundle.getBoolean("isFromProfileKyc") -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, VerifyIdentityFragment::class.java
                    ).forResult(kycSuccessResult).start()
                    dismiss()
                }

                bundle.getBoolean("isRequestSentForWithdraw") -> {
                    activity?.apply {
                        finish()
                    }
                    dismiss()
                }

                bundle.getBoolean("isSignUp") -> {
                    session.isLoggedIn = true
                    navigator.loadActivity(HomeActivity::class.java).byFinishingAll().start()
                    dismiss()
                }

                bundle.getBoolean("isForLogout") -> {
                    callLogoutAPI()
                    dismiss()
                }

                bundle.getBoolean("isForDeleteAccount") -> {
                    callDeleteAccountAPI()
                    dismiss()
                }

                else -> {
                    navigator.loadActivity(AuthActivity::class.java, LoginFragment::class.java)
                        .byFinishingAll().start()
                    dismiss()
                }
            }
        }

        buttonCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun callLogoutAPI() {
        showLoader()
        loginViewModel.logout()
    }

    private fun callDeleteAccountAPI() {
        showLoader()
        loginViewModel.deleteAccount()
    }

    private fun observeLiveData() {
        loginViewModel.logoutLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    val sharedPrefs = requireActivity().getSharedPreferences("step_tracking_prefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit().clear().apply()
                    logout()
                }

                else -> {
                    hideLoader()
                    showMessage(responseBody.message)
                }
            }
        })

        loginViewModel.deleteAccountLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    val sharedPrefs = requireActivity().getSharedPreferences("step_tracking_prefs", Context.MODE_PRIVATE)
                    sharedPrefs.edit().clear().apply()
                    logout()
                }

                else -> {
                    hideLoader()
                    showMessage(responseBody.message)
                }
            }
        })
    }
}