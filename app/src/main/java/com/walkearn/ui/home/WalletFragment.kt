package com.walkearn.ui.home

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.databinding.WalletFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletFragment : BaseFragment<WalletFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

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

    private var successMessage: String? = null

    private val withDrawSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("withDrawSuccess")?.let {
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("withDrawSuccess", it)
                        setResult(Activity.RESULT_OK, intent)
                        finish()
                    }
                }
            }
        }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): WalletFragmentBinding {
        return WalletFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() = with(binding) {
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun setClickListener() = with(binding) {
        buttonRequestWithdraw.setOnClickListener {
            if (session.user?.isKyc == "1") {
                navigator.loadActivity(
                    IsolatedActivity::class.java, WithdrawCoinFragment::class.java
                ).forResult(withDrawSuccessResult).start()
            } else {
                val successBottomSheet = SuccessBottomSheet {
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("withDrawSuccess", it)
                        setResult(Activity.RESULT_OK, intent)
                        finish()
                    }
                }
                val bundle = Bundle()
                bundle.putBoolean("isForWithdraw", true)
                successBottomSheet.arguments = bundle
                successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
            }
            //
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

    private fun observeLiveData() {
        loginViewModel.getUserDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    responseBody.data?.let {
                        session.user = it
                        session.userSession = it.token.toString()
                        showMessage(successMessage.toString())
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }
}