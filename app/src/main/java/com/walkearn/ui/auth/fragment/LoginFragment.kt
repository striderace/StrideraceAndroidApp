package com.walkearn.ui.auth.fragment

import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.databinding.AuthFragmentLoginBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.activity.HomeActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : BaseFragment<AuthFragmentLoginBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean,
    ): AuthFragmentLoginBinding {
        return AuthFragmentLoginBinding.inflate(inflater, container, attachToRoot)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        setUpTextDecorator()
        setUpClickListener()
    }

    private fun setUpTextDecorator() = with(binding) {
        TextDecorator.decorate(
            textViewNotHaveAccount, textViewNotHaveAccount.trimmedText
        ).setTextColor(R.color.colorAccent, getString(R.string.label_sign_up)).setTypeface(
            ResourcesCompat.getFont(requireContext(), R.font.golos_bold),
            getString(R.string.label_sign_up)
        ).makeTextClickable(
            false, getString(R.string.label_sign_up)
        ) { _, _ ->
            navigator.load(SignUpFragment::class.java).replace(true)
        }.setBackgroundColor(
            android.R.color.black, getString(R.string.label_sign_up)
        ).build()
    }

    private fun setUpClickListener() = with(binding) {
        imageViewPassword.setOnClickListener {
            showHidePassword(imageViewPassword)
        }

        buttonLogin.setOnClickListener {
            validate()
        }

        textViewForgotPassword.setOnClickListener {
            navigator.load(ForgotPasswordFragment::class.java).replace(true)
        }
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextEmail).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_email)).checkValidEmail()
                .errorMessage(getString(R.string.validation_please_enter_valid_email)).check()

            validator.submit(editTextPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_password)).check()

            callLoginAPI()

        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    private fun showHidePassword(view: View) = with(binding) {
        if (view.id == R.id.imageViewPassword) {
            if (editTextPassword.transformationMethod.equals(
                    PasswordTransformationMethod.getInstance()
                )
            ) {
                editTextPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
                editTextPassword.setSelection(
                    editTextPassword.text?.length ?: 0
                )
                (view as AppCompatImageView).setImageResource(R.drawable.ic_password_show)
            } else {
                (view as AppCompatImageView).setImageResource(R.drawable.ic_password_hide)
                editTextPassword.transformationMethod = PasswordTransformationMethod.getInstance()
                editTextPassword.setSelection(
                    editTextPassword.text?.length ?: 0
                )
            }
        }
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    private fun callLoginAPI() = with(binding) {
        showLoader()
        loginViewModel.login(
            LoginRequest(
                deviceId = session.deviceToken,
                deviceType = "A",
                email = editTextEmail.trimmedText,
                password = editTextPassword.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.loginLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                        session.user = it
                        session.userSession = it.token.toString()
                        session.isLoggedIn = true
                        navigator.loadActivity(HomeActivity::class.java).byFinishingAll().start()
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