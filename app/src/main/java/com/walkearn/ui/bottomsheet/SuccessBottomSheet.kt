package com.walkearn.ui.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.databinding.SuccessDialogBinding
import com.walkearn.ui.activity.AuthActivity
import com.walkearn.ui.base.BaseDialogFragment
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
            textViewDetails.text =
                "Before you can withdraw coins, please ensure you have completed the KYC process and provided your bank details. Withdrawals will only be processed once your identity is verified."
        }
    }

    private fun setUpClickListener() = with(binding) {
        buttonBackToLogin.setOnClickListener {
            navigator.loadActivity(AuthActivity::class.java).byFinishingAll().start()
        }

        buttonCancel.setOnClickListener {
            dismiss()
        }
    }
}