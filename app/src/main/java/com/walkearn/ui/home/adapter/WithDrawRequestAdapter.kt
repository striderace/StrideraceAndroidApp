package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.walkearn.R
import com.walkearn.data.pojo.response.WithDrawListResponse
import com.walkearn.databinding.WithdrawCoinsRowItemBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.Formatter
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.toBinding

class WithDrawRequestAdapter :
    AdvanceRecycleViewAdapter<WithDrawRequestAdapter.ViewHolder, WithDrawListResponse>() {

    inner class ViewHolder(
        private val binding: WithdrawCoinsRowItemBinding
    ) : BaseHolder<WithDrawListResponse>(binding.root) {

        override fun bind(item: WithDrawListResponse) = with(binding) {
            textViewCoins.text = item.amount?.toFloat().currencyNumberFormatter()
            textViewStatus.text = item.status.toString()
            textViewDate.text = Formatter.format(
                item.insertdate.toString(), Formatter.YYYY_MM_DD_HH_MM_SS, Formatter.DD_MMM_YYYY_hh_mm_aa, true
            )

            when {
                item.status.toString() == "Pending" -> {
                    textViewStatus.setTextColor(
                        ContextCompat.getColor(
                            context, R.color.orange
                        )
                    )
                }

                item.status.toString() == "Active" -> {
                    textViewStatus.text = getString(R.string.lable_credited)
                    textViewStatus.setTextColor(
                        ContextCompat.getColor(
                            context, R.color.colorAccent
                        )
                    )
                }

                item.status.toString() == "Reject" -> {
                    textViewStatus.text = getString(R.string.label_rejected)
                    textViewStatus.setTextColor(
                        ContextCompat.getColor(
                            context, R.color.colorError
                        )
                    )
                }
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}