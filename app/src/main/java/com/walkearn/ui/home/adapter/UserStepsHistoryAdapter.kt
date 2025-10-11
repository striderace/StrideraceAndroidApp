package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.pojo.response.GetUserStepsHistoryResponse
import com.walkearn.databinding.ReferralLogRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.toBinding

class UserStepsHistoryAdapter :
    AdvanceRecycleViewAdapter<UserStepsHistoryAdapter.ViewHolder, GetUserStepsHistoryResponse>() {

    inner class ViewHolder(
        private val binding: ReferralLogRowItemBinding
    ) : BaseHolder<GetUserStepsHistoryResponse>(binding.root) {

        override fun bind(item: GetUserStepsHistoryResponse) = with(binding) {
            textViewReferTo.text = item.date?.uppercase()
            textViewCoins.text = item.dailyStep.toString()
            textViewPercentage.hide()
            textViewDate.hide()
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}