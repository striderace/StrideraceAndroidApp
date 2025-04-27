package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.data.response.PushNotificationResponse
import com.walkearn.data.response.RulesResponse
import com.walkearn.databinding.NotificationFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.NotificationsAdapter
import com.walkearn.ui.home.adapter.RulesAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RulesFragment : BaseFragment<NotificationFragmentBinding>() {

    private val rulesAdapter by lazy {
        RulesAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean
    ): NotificationFragmentBinding {
        return NotificationFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setAdapter()
    }

    private fun setAdapter() = with(binding) {
        recyclerView.apply {
            adapter = rulesAdapter
            rulesAdapter.setItems(
                arrayListOf(
                    RulesResponse(
                        title = "Accuracy of Information",
                        message = "Ensure that all the details you provide (such as personal information, KYC documents, and payment details) are accurate and up to date."
                    ),
                    RulesResponse(
                        title = "Eligibility for Withdrawals",
                        message = "Users must complete the KYC process before being eligible to withdraw coins or currency from their wallet."
                    ),
                    RulesResponse(
                        title = "Daily Step Tracking",
                        message = "Steps are counted only when the app is actively tracking. Your total step count resets every 12 A.M. daily."
                    ),
                    RulesResponse(
                        title = "Coin Earning Limits",
                        message = "The number of coins you can earn each day is based on your physical activity. Coin earning may be capped depending on system settings."
                    ),
                    RulesResponse(
                        title = "Valid Wallet Details",
                        message = "Ensure that your wallet details (Bkash, Nagad, or bank) are correct. Withdrawals will only be processed to the wallets you’ve provided."
                    ),
                ), 1
            )
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_rules))
            .setToolbarTitleColor(R.color.white)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}