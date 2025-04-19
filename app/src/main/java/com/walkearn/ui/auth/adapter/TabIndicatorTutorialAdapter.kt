package com.walkearn.ui.auth.adapter

import android.annotation.SuppressLint
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.data.pojo.request.TutorialContent
import com.walkearn.databinding.RowIndicatorBinding
import com.walkearn.utils.extension.isInVisible
import com.walkearn.utils.extension.show
import com.walkearn.utils.extension.toBinding

class TabIndicatorTutorialAdapter(var list: ArrayList<TutorialContent>) :
    RecyclerView.Adapter<TabIndicatorTutorialAdapter.ViewHolder>() {

    var selectedPosition = 0

    @SuppressLint("NotifyDataSetChanged")
    fun updateSelectedPosition(pos: Int) {
        selectedPosition = pos
        notifyDataSetChanged()
    }

    inner class ViewHolder(private val binding: RowIndicatorBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun onBind() = with(binding) {
            if (adapterPosition == selectedPosition) {
                selectedDot.show()
            } else {
                selectedDot.isInVisible(true)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.onBind()
    }

    override fun getItemCount(): Int {
        return list.size
    }

}