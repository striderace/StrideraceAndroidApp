package com.walkearn.ui.bottomsheet

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.databinding.StepsCompletedDialogBinding
import com.walkearn.ui.base.BaseDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class StepCountCompletedBottomSheet : BaseDialogFragment<StepsCompletedDialogBinding>() {


    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): StepsCompletedDialogBinding {
        return StepsCompletedDialogBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        isCancelable = false
        setUpClickListener()
    }


    private fun setUpClickListener() = with(binding) {
        buttonOk.setOnClickListener {
            dismissAllowingStateLoss()
        }

        buttonCancel.setOnClickListener {
            dismissAllowingStateLoss()
        }
    }
}