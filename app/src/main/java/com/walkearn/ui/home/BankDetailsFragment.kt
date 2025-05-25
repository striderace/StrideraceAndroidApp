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
import com.walkearn.databinding.BankDetailsFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BankDetailsFragment : BaseFragment<BankDetailsFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): BankDetailsFragmentBinding {
        return BankDetailsFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        setUpData()
        setClickListener()
    }

    private fun setUpData() = with(binding) {
        editTextBankName.setText(session.user?.bankName)
        editTextAccountNumber.setText(session.user?.accountNumber)
        editTextConfAccountNumber.setText(session.user?.accountNumber)
        editTextAccountHolderName.setText(session.user?.accountHolderName)
        editTextIBANNumber.setText(session.user?.ibanNumber)
    }

    private fun setClickListener() = with(binding) {
        buttonUpdate.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextBankName).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_bank_name)).check()

            validator.submit(editTextAccountNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_account_number))
                .check()

            validator.submit(editTextConfAccountNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_re_enter_account_number))
                .matchString(editTextAccountNumber.trimmedText)
                .errorMessage(getString(R.string.validation_account_number_mismatch)).check()

            validator.submit(editTextAccountHolderName).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_account_holder_name))
                .check()

            validator.submit(editTextIBANNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_swift_code))
                .check()

            callAddUpdateBankDetailsAPI()


        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    private fun callAddUpdateBankDetailsAPI() = with(binding) {
        showLoader()
        loginViewModel.addUpdateBank(
            SignUpRequest(
                bankName = editTextBankName.trimmedText,
                accountNumber = editTextConfAccountNumber.trimmedText,
                accountHolderName = editTextAccountHolderName.trimmedText,
                ibanNumber = editTextIBANNumber.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.addUpdateBankLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("bankAddUpdateSuccess", responseBody.message)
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

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.label_bank_details))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}