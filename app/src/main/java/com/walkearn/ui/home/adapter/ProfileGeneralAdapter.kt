package com.walkearn.ui.home.adapter

import android.graphics.Color
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import com.walkearn.R
import com.walkearn.data.response.ProfileGeneralData
import com.walkearn.databinding.ItemRowProfileGeneralBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.extension.toBinding

class ProfileGeneralAdapter :
    AdvanceRecycleViewAdapter<ProfileGeneralAdapter.ViewHolder, ProfileGeneralData>() {

    inner class ViewHolder(
        private val binding: ItemRowProfileGeneralBinding
    ) : BaseHolder<ProfileGeneralData>(binding.root) {

        override fun bind(item: ProfileGeneralData) = with(binding) {

            // Method 3: Use hex color values
            val gradientColors = intArrayOf(
                Color.parseColor("#FFB800"),
                Color.parseColor("#05FFB800"),
                Color.parseColor("#FFB700")
            )

            // Method 3: Use hex color values
            val whitegradientColors = intArrayOf(
                Color.parseColor("#05FFFFFF"),
                Color.parseColor("#0FFFFFFF"),
                Color.parseColor("#29FFFFFF")
            )

            if (adapterPosition == 0 || adapterPosition ==1){
                rootLayout.gradientStrokeColors= gradientColors
                imageViewBackLayer.loadImageFromServerAny(R.drawable.bg_orange_5)
            }else{
                rootLayout.gradientStrokeColors= whitegradientColors
                imageViewBackLayer.loadImageFromServerAny(R.drawable.ok_bg_image)
            }
            imageViewIcon.loadImageFromServerAny(item.icon)
            textViewTitle.text = item.title
            textViewDescription.text = item.message
            root.setOnClickListener {
                onClickPositionListener?.invoke(item,adapterPosition)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}