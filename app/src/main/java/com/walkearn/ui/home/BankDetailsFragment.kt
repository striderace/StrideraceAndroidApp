package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.databinding.BankDetailsFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BankDetailsFragment : BaseFragment<BankDetailsFragmentBinding>() {

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean
    ): BankDetailsFragmentBinding {
        return BankDetailsFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setClickListener()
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
                .check()

            validator.submit(editTextAccountHolderName).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_account_holder_name))
                .check()

            validator.submit(editTextIBANNumber).checkEmpty()
                .errorMessage(getString(R.string.validation_message_please_enter_iban_number))
                .check()

            navigator.goBack()


        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.label_bank_details))
            .setToolbarTitleColor(R.color.white)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}