package com.walkearn.ui.home.adapter

import android.view.View
import android.view.ViewGroup
import com.walkearn.data.pojo.response.ReferralLogListResponse
import com.walkearn.databinding.ReferralLogRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.Formatter
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.toBinding

class ReferralLogAdapter :
    AdvanceRecycleViewAdapter<ReferralLogAdapter.ViewHolder, ReferralLogListResponse>() {

    inner class ViewHolder(
        private val binding: ReferralLogRowItemBinding
    ) : BaseHolder<ReferralLogListResponse>(binding.root) {

        override fun bind(item: ReferralLogListResponse) = with(binding) {
            textViewReferTo.text = item.referralName.toString()
            textViewCoins.text = item.amount?.toFloat().currencyNumberFormatter()
            if (item.per.isNullOrEmpty()) {
                textViewPercentage.visibility = View.INVISIBLE
            } else {
                textViewPercentage.text = String.format("%s", item.per + "% of Subscription")
            }
            textViewDate.text = Formatter.format(
                item.insertdate.toString(),
                Formatter.YYYY_MM_DD_HH_MM_SS,
                Formatter.DD_MMM_YYYY_hh_mm_aa,
                true
            )
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}