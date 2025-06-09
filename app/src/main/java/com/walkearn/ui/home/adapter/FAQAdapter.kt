package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.response.FaqResponse
import com.walkearn.databinding.FaqRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.toBinding

class FAQAdapter : AdvanceRecycleViewAdapter<FAQAdapter.ViewHolder, FaqResponse>() {

    inner class ViewHolder(
        private val binding: FaqRowItemBinding
    ) : BaseHolder<FaqResponse>(binding.root) {

        override fun bind(item: FaqResponse) = with(binding) {
            textViewQuestionNumber.text = String.format("%s.", "${adapterPosition + 1}")
            textViewQuestion.text = item.question
            textViewAnswer.text = item.answer
            root.setOnClickListener {
                onClickListener?.invoke(item)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}