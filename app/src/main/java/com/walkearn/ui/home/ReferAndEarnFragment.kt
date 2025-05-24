package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.data.response.HowItWorksResponse
import com.walkearn.databinding.ReferAndEarnFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.HowIWorksAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReferAndEarnFragment : BaseFragment<ReferAndEarnFragmentBinding>() {

    private val howIWorksAdapter by lazy {
        HowIWorksAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean
    ): ReferAndEarnFragmentBinding {
        return ReferAndEarnFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        binding.textViewReferralCode.text = session.user?.referralCode
        setAdapter()
        setClickListener()
    }

    private fun setAdapter() = with(binding) {
        recyclerView.apply {
            adapter = howIWorksAdapter
            howIWorksAdapter.setItems(
                arrayListOf(
                    HowItWorksResponse(
                        title = "1. Get Your Referral Code",
                        message = "ou’ll get a unique referral code after signing up or logging in."
                    ),
                    HowItWorksResponse(
                        title = "2. Share Your Code",
                        message = "ou’ll get a unique referral code after signing up or logging in."
                    ),
                    HowItWorksResponse(
                        title = "3. Friend Signs Up & Subscribes",
                        message = "You both get rewards based on their subscription amount!"
                    ),
                ), 1
            )
        }
    }

    private fun setClickListener() = with(binding) {

    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}