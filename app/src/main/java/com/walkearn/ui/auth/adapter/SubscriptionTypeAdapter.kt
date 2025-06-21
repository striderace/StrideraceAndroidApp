package com.walkearn.ui.auth.adapter

import android.view.ViewGroup
import com.walkearn.data.pojo.response.GetSubscriptionListResponse
import com.walkearn.databinding.AuthSubscriptionPackageRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.toBinding

class SubscriptionTypeAdapter :
    AdvanceRecycleViewAdapter<SubscriptionTypeAdapter.ViewHolder, GetSubscriptionListResponse>() {

    inner class ViewHolder(
        private val binding: AuthSubscriptionPackageRowItemBinding
    ) : BaseHolder<GetSubscriptionListResponse>(binding.root) {

        override fun bind(item: GetSubscriptionListResponse) = with(binding) {
            textViewPlanType.text = item.name
            textViewAmount.text = item.price.currencyNumberFormatter()
            textViewPercentage.text = String.format("(%s)", item.percentage + "%")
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
        lastItemSelectedPos = getItemIndex(items?.find { it.isSelected })
        return ViewHolder(parent.toBinding())
    }
}