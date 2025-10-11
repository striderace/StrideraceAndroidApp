package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.pojo.response.GetUserSubscriptionDetailsResponse
import com.walkearn.data.pojo.response.ReferralLogListResponse
import com.walkearn.databinding.ReferralLogRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.Formatter
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.toBinding

class SubscriptionDetailsAdapter :
    AdvanceRecycleViewAdapter<SubscriptionDetailsAdapter.ViewHolder, GetUserSubscriptionDetailsResponse>() {

    inner class ViewHolder(
        private val binding: ReferralLogRowItemBinding
    ) : BaseHolder<GetUserSubscriptionDetailsResponse>(binding.root) {

        override fun bind(item: GetUserSubscriptionDetailsResponse) = with(binding) {
            textViewReferTo.text = item.subName?.uppercase()
            textViewCoins.text = item.bal?.toFloat().currencyNumberFormatter()
            textViewPercentage.text = String.format("Validity: %s", item.startDate + " to " + item.endDate)
            textViewDate.hide()
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}