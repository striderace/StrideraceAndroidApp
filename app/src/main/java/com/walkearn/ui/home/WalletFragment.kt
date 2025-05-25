package com.walkearn.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.bundleOf
import com.walkearn.R
import com.walkearn.databinding.WalletFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletFragment : BaseFragment<WalletFragmentBinding>() {

    companion object {
        const val TOTAL_EARNED_COIN = "totalEarnedCoins"
        const val TOTAL_AVAILABLE = "totalAvailable"
        const val TOTAL_WITHDRAW = "totalWithdraw"

        fun createBundle(
            totalEarnedCoin: Float, totalAvailableCoin: Float, totalWithdrawCoin: Float
        ) = bundleOf(
            TOTAL_EARNED_COIN to totalEarnedCoin,
            TOTAL_AVAILABLE to totalAvailableCoin,
            TOTAL_WITHDRAW to totalWithdrawCoin
        )
    }

    private val getTotalEarnedCoins by lazy {
        arguments?.getFloat(TOTAL_EARNED_COIN)
    }

    private val getTotalAvailableCoin by lazy {
        arguments?.getFloat(TOTAL_AVAILABLE)
    }

    private val getTotalWithdraw by lazy {
        arguments?.getFloat(TOTAL_WITHDRAW)
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): WalletFragmentBinding {
        return WalletFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() = with(binding) {
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun setClickListener() = with(binding) {
        buttonRequestWithdraw.setOnClickListener {
            val successBottomSheet = SuccessBottomSheet()
            val bundle = Bundle()
            bundle.putBoolean("isForWithdraw", true)
            successBottomSheet.arguments = bundle
            successBottomSheet.show(childFragmentManager, successBottomSheet.tag)

            //navigator.loadActivity(IsolatedActivity::class.java, WithdrawCoinFragment::class.java).start()
        }
    }

    private fun setUpData() = with(binding) {
        textViewTotalBalance.text =
            String.format("%s\nTotal Earned Coins", getTotalEarnedCoins.currencyNumberFormatter())
        textViewAvailableCoin.text =
            String.format("%s\nTotal Available", getTotalAvailableCoin.currencyNumberFormatter())
        textViewWithdraw.text =
            String.format("%s\nTotal Withdraw", getTotalWithdraw.currencyNumberFormatter())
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
            .setBackButtonIcon(R.drawable.ic_back).setToolbarTitle(getString(R.string.title_wallet))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}