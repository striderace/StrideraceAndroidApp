package com.walkearn.ui.home.adapter

import android.view.ViewGroup
import com.walkearn.data.response.ProfileGeneralData
import com.walkearn.databinding.ItemRowProfileSettingSubBinding
import com.walkearn.ui.base.adavancedrecyclerview.AdvanceRecycleViewAdapter
import com.walkearn.ui.base.adavancedrecyclerview.BaseHolder
import com.walkearn.utils.extension.toBinding

class ProfileSettingsAdapter :
    AdvanceRecycleViewAdapter<ProfileSettingsAdapter.ViewHolder, ProfileGeneralData>() {

    inner class ViewHolder(
        private val binding: ItemRowProfileSettingSubBinding
    ) : BaseHolder<ProfileGeneralData>(binding.root) {

        override fun bind(item: ProfileGeneralData) = with(binding) {
            textViewTitle.text = item.title
            root.setOnClickListener {
                onClickListener?.invoke(item)
            }
        }
    }

    override fun createDataHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(parent.toBinding())
    }
}