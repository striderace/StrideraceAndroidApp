package com.walkearn.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.databinding.WithdrawCoinFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WithdrawCoinFragment : BaseFragment<WithdrawCoinFragmentBinding>() {

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): WithdrawCoinFragmentBinding {
        return WithdrawCoinFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setUpData()
        setTextDecoration()
        setClickListener()
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextCoin).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_withdraw_coin)).check()

            if (editTextCoin.trimmedText > session.user?.earning.toString()) {
                throw ApplicationException(getString(R.string.validation_please_enter_valid_withdraw_coin))
            }

            validator.submit(editTextBankName).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_bank_name)).check()

            validator.submit(editTextAccountNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_account_number))
                .check()

            validator.submit(editTextConfAccountNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_re_enter_account_number))
                .check()

            validator.submit(editTextAccountHolderName).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_account_holder_name))
                .check()

            validator.submit(editTextIBANNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_iban_number))
                .check()

            val successBottomSheet = SuccessBottomSheet()
            val bundle = Bundle()
            bundle.putBoolean("isRequestSentForWithdraw", true)
            successBottomSheet.arguments = bundle
            successBottomSheet.show(childFragmentManager, successBottomSheet.tag)


        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    private fun setClickListener() = with(binding) {
        buttonRequestWithdraw.setOnClickListener {
            validate()
        }
    }

    private fun setUpData() = with(binding) {
        textViewTotalBalance.text =
            String.format("%s Total Available", session.user?.earning.currencyNumberFormatter())
        editTextCoin.setText(session.user?.earning.toString())
        editTextBankName.setText(session.user?.bankName)
        editTextAccountNumber.setText(session.user?.accountNumber)
        editTextConfAccountNumber.setText(session.user?.accountNumber)
        editTextAccountHolderName.setText(session.user?.accountHolderName)
        editTextIBANNumber.setText(session.user?.ibanNumber)
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewTotalBalance, textViewTotalBalance.text.toString()
        ).setTextColor(
            R.color.whiteOpacity80, "Total Available"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Total Available"
        ).build()
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_withdraw_coin))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}