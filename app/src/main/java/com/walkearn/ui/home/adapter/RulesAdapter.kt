package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.response.PushNotificationResponse
import com.walkearn.data.response.RulesResponse
import com.walkearn.databinding.ItemRowNotificationBinding
import com.walkearn.databinding.ItemRowRulesBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.toBinding

class RulesAdapter :
    AdvanceRecycleViewAdapter<RulesAdapter.ViewHolder, RulesResponse>() {

    inner class ViewHolder(
        private val binding: ItemRowRulesBinding
    ) : BaseHolder<RulesResponse>(binding.root) {

        override fun bind(item: RulesResponse) = with(binding) {
            textViewTitle.text = item.title
            textViewSubTitle.text = item.message
            root.setOnClickListener {
                onClickListener?.invoke(item)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}