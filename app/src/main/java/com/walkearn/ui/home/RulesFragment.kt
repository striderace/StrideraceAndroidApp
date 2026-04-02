package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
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
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL,false)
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
                        title = "How to earn the coins?",
                        message = "To begin earning, users must first purchase a subscription. Once the subscription is purchased and approved by the admin, users can start earning by walking 200 steps daily. Once user completes the daily 200 steps, coins will be credited into the wallet."
                    ),
                    RulesResponse(
                        title = "How coins credit calculation works?",
                        message = "Once the user purchases a subscription, coins will be credited based on the return percentage of that subscription. For example, if the user purchases the Basic Plan for BDT 2000, it offers a return of 0.3% per step. So, for 10 steps: 10 steps × 0.3 = BDT 3."
                    ),
                    RulesResponse(
                        title = "Can I purchase multiple subscription?",
                        message = "You can purchase multiple subscriptions at any time. If you purchase the Basic Plan twice, the return percentage will be multiplied accordingly. For example, purchasing the Basic Plan (BDT 2000 with a 0.3% return) twice means a total of BDT 4000 with a 0.6% return. In this case, for 10 steps: 10 steps × 0.6 = BDT 6 will be credited."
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