package com.walkearn.ui.home

import android.graphics.Outline
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import com.walkearn.R
import com.walkearn.data.response.PushNotificationResponse
import com.walkearn.databinding.NotificationFragmentBinding
import com.walkearn.databinding.WalletFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.ui.home.adapter.NotificationsAdapter
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletFragment : BaseFragment<WalletFragmentBinding>() {

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean
    ): WalletFragmentBinding {
        return WalletFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() = with(binding){
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun setClickListener() = with(binding){
        buttonRequestWithdraw.setOnClickListener {
            val successBottomSheet = SuccessBottomSheet()
            val bundle = Bundle()
            bundle.putBoolean("isForWithdraw", true)
            successBottomSheet.arguments = bundle
            successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
        }
    }

    private fun setUpData() = with(binding) {
        textViewTotalBalance.text = String.format("%s", "500\nTotal Earned Coins")
        textViewAvailableCoin.text = String.format("%s", "300\nTotal Available")
        textViewWithdraw.text = String.format("%s", "600\nTotal Withdraw")
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.whiteOpacity80, "Total Earned Coins"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Earned Coins"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Earned Coins"
        ).build()

        TextDecorator.decorate(
            textViewAvailableCoin, textViewAvailableCoin.text.toString()
        ).setTextColor(
            R.color.whiteOpacity50, "Total Available"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Available"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Available"
        ).build()

        TextDecorator.decorate(
            textViewWithdraw, textViewWithdraw.text.toString()
        ).setTextColor(
            R.color.whiteOpacity50, "Total Withdraw"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Withdraw"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Total Withdraw"
        ).build()
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_wallet))
            .setToolbarTitleColor(R.color.white)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}