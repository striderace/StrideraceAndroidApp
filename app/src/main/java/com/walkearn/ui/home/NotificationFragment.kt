package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.data.response.PushNotificationResponse
import com.walkearn.databinding.NotificationFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.NotificationsAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationFragment : BaseFragment<NotificationFragmentBinding>() {

    private val notificationsAdapter by lazy {
        NotificationsAdapter()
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
            adapter = notificationsAdapter
            notificationsAdapter.setItems(
                arrayListOf(
                    PushNotificationResponse(
                        title = "Payment Successful",
                        message = "Your payment of \$9.99 for Premium Plan was successful."
                    ),
                    PushNotificationResponse(
                        title = "Payment Failed",
                        message = "We couldn’t process your payment. Please update your billing info."
                    ),
                    PushNotificationResponse(
                        title = "Subscription Renewal Reminder",
                        message = "Your subscription will renew on April 25, 2025."
                    ),
                    PushNotificationResponse(
                        title = "Subscription Activated",
                        message = "You’ve successfully subscribed to the Monthly Plan."
                    ),
                ), 1
            )
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_notifications))
            .setToolbarTitleColor(R.color.white)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}