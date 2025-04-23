package com.walkearn.ui.auth.fragment

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.databinding.AuthForgotPasswordFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ForgotPasswordFragment : BaseFragment<AuthForgotPasswordFragmentBinding>() {

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean,
    ): AuthForgotPasswordFragmentBinding {
        return AuthForgotPasswordFragmentBinding.inflate(inflater, container, attachToRoot)
    }

    override fun bindData() {
        setUpClickListener()
    }

    private fun setUpClickListener() = with(binding) {
        imageViewBack.setOnClickListener {
            navigator.goBack()
        }

        buttonSubmit.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextEmail).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_email)).checkValidEmail()
                .errorMessage(getString(R.string.validation_please_enter_valid_email)).check()

            navigator.load(OTPVerificationFragment::class.java)
                .setBundle(OTPVerificationFragment.createBundle(isFromSignUp = false)).replace(true)

        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }
}