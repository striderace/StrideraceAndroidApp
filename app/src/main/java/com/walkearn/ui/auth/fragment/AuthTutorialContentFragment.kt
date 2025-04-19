package com.walkearn.ui.auth.fragment

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.data.pojo.request.TutorialContent
import com.walkearn.databinding.AuthTutorialContentFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.loadImageFromServerAny
import dagger.hilt.android.AndroidEntryPoint

@Suppress("DEPRECATION")
@AndroidEntryPoint
class AuthTutorialContentFragment : BaseFragment<AuthTutorialContentFragmentBinding>() {

    private val getTutorialContentData by lazy {
        arguments?.getParcelableArrayList<TutorialContent>("tutorialContent")
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): AuthTutorialContentFragmentBinding {
        return AuthTutorialContentFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setUpData()
    }

    private fun setUpData() = with(binding) {
        imageViewTutorial.loadImageFromServerAny(getTutorialContentData?.getOrNull(0)?.image)
        textViewTitle.text = getTutorialContentData?.getOrNull(0)?.tutorialTextTitle
        textViewDetails.text = getTutorialContentData?.getOrNull(0)?.tutorialTextDetails
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }
}