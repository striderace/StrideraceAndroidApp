package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.databinding.HomeFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.SubscriptionFragment
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : BaseFragment<HomeFragmentBinding>() {

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): HomeFragmentBinding {
        return HomeFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun setClickListener() = with(binding) {
        imageViewPlayPause.setOnClickListener {
            it.isSelected = !it.isSelected
        }

        imageViewNotification.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, NotificationFragment::class.java)
                .start()
        }

        layoutLevel.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, SubscriptionFragment::class.java)
                .addBundle(
                    SubscriptionFragment.createBundle(
                        isFromSignUp = false
                    )
                ).start()
        }

        layoutRules.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, RulesFragment::class.java).start()
        }

        layoutTotalBalance.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, WalletFragment::class.java).start()
        }

        layoutReferEarn.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, ReferAndEarnFragment::class.java)
                .start()
        }

        imageViewUserIcon.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, ProfileFragment::class.java)
                .start()
        }
    }

    private fun setUpData() = with(binding) {
        textViewUserGreetings.text = String.format("%s", "Hello! John")
        textViewTotalSteps.text = String.format("%s", "5000\nTotal Steps")
        textViewTotalBalance.text = String.format("%s", "100\nTotal Balance")
        textViewLevel.text = String.format("%s", "Bronze Level")
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewUserGreetings, textViewUserGreetings.text.toString()
        ).setTextColor(
            R.color.white, "Hello!"
        ).setTypeface(
            getFont(R.font.golos_regular, requireContext()), "Hello!"
        ).build()

        TextDecorator.decorate(
            textViewTotalSteps, textViewTotalSteps.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Steps"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Steps"
        ).build()

        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.colorGray, "Total Balance"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Balance"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Balance"
        ).build()
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }
}