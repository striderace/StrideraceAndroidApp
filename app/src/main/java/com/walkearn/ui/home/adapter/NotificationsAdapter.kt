package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.response.PushNotificationResponse
import com.walkearn.databinding.ItemRowNotificationBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.Formatter
import com.walkearn.utils.extension.toBinding

class NotificationsAdapter :
    AdvanceRecycleViewAdapter<NotificationsAdapter.ViewHolder, PushNotificationResponse>() {

    inner class ViewHolder(
        private val binding: ItemRowNotificationBinding
    ) : BaseHolder<PushNotificationResponse>(binding.root) {

        override fun bind(item: PushNotificationResponse) = with(binding) {
            textViewTitle.text = when (item.notificationType.toString()) {
                "Admin_notification" -> "Admin"
                "Request_reject" -> "Request Rejected"
                "Request_accepted" -> "Request Accepted"
                "Subscription_inactive" -> "Subscription Cancelled"
                else -> "Admin"
            }
            textViewSubTitle.text = item.message
            textViewDateTime.text = Formatter.format(
                item.insertdate, Formatter.YYYY_MM_DD_HH_MM_SS, Formatter.DD_MMM_YYYY_hh_mm_aa, true
            )
            root.setOnClickListener {
                onClickListener?.invoke(item)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}