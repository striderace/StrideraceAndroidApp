package com.walkearn.ui.home

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.WithdrawCoinFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.show
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WithdrawCoinFragment : BaseFragment<WithdrawCoinFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): WithdrawCoinFragmentBinding {
        return WithdrawCoinFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        callGetAdminBankDetailsAPI()
        setTextDecoration()
        setClickListener()
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextCoin).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_withdraw_coin)).check()

            if (editTextCoin.trimmedText.toFloat() > session.user?.earning.toString()
                    .toFloat() || editTextCoin.trimmedText.startsWith(
                    "0"
                )
            ) {
                throw ApplicationException(getString(R.string.validation_please_enter_valid_withdraw_coin))
            }

            if (editTextCoin.trimmedText.toFloat() < 50.0) {
                throw ApplicationException("You can withdraw minimum BDT 50")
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

            callWithDrawRequestAPI()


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
        val isBankMissing = session.user?.bankName.isNullOrEmpty()
        //val isBkashMissing = session.user?.bkash.isNullOrEmpty()
        //val isNagadMissing = session.user?.nagad.isNullOrEmpty()
        //val isMobileWalletMissing = isBkashMissing && isNagadMissing
        if (isBankMissing) {
            layoutBankDetails.hide()
            buttonRequestWithdraw.hide()
            textViewAddBankDetailsMessage.show()
        } else {
            layoutBankDetails.hide()
            buttonRequestWithdraw.show()
            textViewAddBankDetailsMessage.hide()
        }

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

    private fun callGetAdminBankDetailsAPI() {
        showLoader()
        loginViewModel.getAdminBankDetails()
    }

    private fun callWithDrawRequestAPI() = with(binding) {
        showLoader()
        loginViewModel.sendWithDrawRequest(
            SignUpRequest(
                amount = editTextCoin.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.getAdminBankDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    responseBody.data?.let {
                        if (it.todayPrice.toString().isEmpty().not()) binding.textViewCoins.text =
                            it.todayPrice.currencyNumberFormatter() else binding.textViewCoins.text =
                            String.format("%s", "BDT 0.0")
                        setUpData()
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })

        loginViewModel.sendWithDrawRequestLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("withDrawSuccess", responseBody.message)
                        setResult(Activity.RESULT_OK, intent)
                        finish()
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