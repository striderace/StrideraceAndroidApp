package com.walkearn.ui.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.databinding.SuccessDialogBinding
import com.walkearn.ui.activity.AuthActivity
import com.walkearn.ui.base.BaseDialogFragment
import com.walkearn.ui.home.WithdrawCoinFragment
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.extension.show
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SuccessBottomSheet : BaseDialogFragment<SuccessDialogBinding>() {

    var bundle = Bundle()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): SuccessDialogBinding {
        return SuccessDialogBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        bundle = requireArguments()
        isCancelable = false
        setUpData()
        setUpClickListener()
    }

    private fun setUpData() = with(binding) {
        if (bundle.getBoolean("isSignUp")) {
            textViewSuccess.text = "You're In!"
            textViewDetails.text = "Your account has been successfully created."
        } else if (bundle.getBoolean("isForWithdraw")) {
            buttonCancel.show()
            imageViewSuccess.loadImageFromServerAny(R.drawable.ic_star)
            textViewSuccess.text = "Withdraw the Coin?"
            buttonBackToLogin.text = "Complete KYC"
            textViewDetails.text =
                "Before you can withdraw coins, please ensure you have completed the KYC process and provided your bank details. Withdrawals will only be processed once your identity is verified."
        } else if (bundle.getBoolean("isRequestSentForWithdraw")) {
            buttonCancel.hide()
            imageViewSuccess.loadImageFromServerAny(R.drawable.image_confirmed)
            textViewSuccess.text = "Request Sent!"
            buttonBackToLogin.text = "Ok"
            textViewDetails.text =
                "Your withdrawal request is in. We’ll handle it and send the amount to your bank shortly."
        } else if (bundle.getBoolean("isForDeleteAccount")) {
            buttonCancel.show()
            imageViewSuccess.loadImageFromServerAny(R.drawable.image_app_logo)
            textViewSuccess.text = "Delete Account!"
            buttonBackToLogin.text = "Yes, Delete"
            buttonCancel.text = "No, Thanks"
            textViewDetails.text = "Are you sure want to delete your account?"
        } else if (bundle.getBoolean("isForLogout")) {
            buttonCancel.show()
            imageViewSuccess.loadImageFromServerAny(R.drawable.image_app_logo)
            textViewSuccess.text = "Logout Account!"
            buttonBackToLogin.text = "Yes, Logout"
            buttonCancel.text = "No, Thanks"
            textViewDetails.text = "Are you sure want to Logout your account?"
        }
    }

    private fun setUpClickListener() = with(binding) {
        buttonBackToLogin.setOnClickListener {
            if (bundle.getBoolean("isForWithdraw")) {
                navigator.load(WithdrawCoinFragment::class.java).replace(true)
                dismiss()
            } else if (bundle.getBoolean("isRequestSentForWithdraw")) {
                activity?.apply {
                    finish()
                }
                dismiss()
            } else {
                navigator.loadActivity(AuthActivity::class.java).byFinishingAll().start()
            }
        }

        buttonCancel.setOnClickListener {
            dismiss()
        }
    }
}