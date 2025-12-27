package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.pojo.response.GetUserSubscriptionDetailsResponse
import com.walkearn.databinding.GetSubscriptionListItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.toBinding

class SubscriptionDetailsAdapter :
    AdvanceRecycleViewAdapter<SubscriptionDetailsAdapter.ViewHolder, GetUserSubscriptionDetailsResponse>() {

    inner class ViewHolder(
        private val binding: GetSubscriptionListItemBinding
    ) : BaseHolder<GetUserSubscriptionDetailsResponse>(binding.root) {

        override fun bind(item: GetUserSubscriptionDetailsResponse) = with(binding) {
            textViewReferTo.text = item.subName?.uppercase()
            textViewPercentage.text =
                String.format("Validity: %s", item.startDate + " to " + item.endDate)
            textViewDate.text = item.status.toString()

            if (item.isFree == "1") {
                textViewCoins.text = String.format("%s", "Free")
            } else {
                textViewCoins.text = item.bal?.toFloat().currencyNumberFormatter()
            }

            if (adapterPosition == items?.size!! - 1) {
                viewDivider.hide()
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}