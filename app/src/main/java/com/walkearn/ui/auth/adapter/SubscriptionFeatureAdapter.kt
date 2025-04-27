package com.walkearn.ui.auth.adapter

import android.view.ViewGroup
import com.walkearn.data.response.HowItWorksResponse
import com.walkearn.databinding.ItemRowHowItWorksBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.toBinding

class SubscriptionFeatureAdapter :
    AdvanceRecycleViewAdapter<SubscriptionFeatureAdapter.ViewHolder, HowItWorksResponse>() {

    inner class ViewHolder(
        private val binding: ItemRowHowItWorksBinding
    ) : BaseHolder<HowItWorksResponse>(binding.root) {

        override fun bind(item: HowItWorksResponse) = with(binding) {
            textViewTitle.text = item.title
            textViewDescription.text = item.message
            root.setOnClickListener {
                onClickListener?.invoke(item)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}