package com.walkearn.ui.bottomsheet

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.databinding.MySubscriptionDialogBinding
import com.walkearn.ui.base.BaseDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MySubscriptionsBottomSheet : BaseDialogFragment<MySubscriptionDialogBinding>() {

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): MySubscriptionDialogBinding {
        return MySubscriptionDialogBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        isCancelable = false
        setUpData()
        setUpClickListener()
    }

    private fun setUpData() = with(binding) {
        textViewDetails.text = session.user?.subscriptionName.toString()
    }

    private fun setUpClickListener() = with(binding) {
        buttonBackToLogin.setOnClickListener {
            dismissAllowingStateLoss()
        }
    }
}