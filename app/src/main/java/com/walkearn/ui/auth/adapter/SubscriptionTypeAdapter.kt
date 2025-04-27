package com.walkearn.ui.auth.adapter

import android.view.ViewGroup
import com.walkearn.data.response.SubscriptionTypeResponse
import com.walkearn.databinding.AuthSubscriptionPackageRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.toBinding

class SubscriptionTypeAdapter :
    AdvanceRecycleViewAdapter<SubscriptionTypeAdapter.ViewHolder, SubscriptionTypeResponse>() {

    inner class ViewHolder(
        private val binding: AuthSubscriptionPackageRowItemBinding
    ) : BaseHolder<SubscriptionTypeResponse>(binding.root) {

        override fun bind(item: SubscriptionTypeResponse) = with(binding) {
            textViewPlanType.text = item.subscriptionType
            textViewAmount.text = item.subscriptionAmount
            textViewPercentage.text = item.subscriptionPercentage
            checkBoxSubscription.isChecked = item.isSelected

            root.setOnClickListener {
                selectSingleItem(adapterPosition) { prevSelectedItem ->
                    prevSelectedItem.isSelected = false
                }
                item.isSelected = true
                notifyItemChanged(adapterPosition)
                onClickListener?.invoke(item)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}