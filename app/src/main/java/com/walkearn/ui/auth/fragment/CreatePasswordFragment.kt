package com.walkearn.ui.auth.fragment

import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.AuthCreatePasswordFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CreatePasswordFragment : BaseFragment<AuthCreatePasswordFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean,
    ): AuthCreatePasswordFragmentBinding {
        return AuthCreatePasswordFragmentBinding.inflate(inflater, container, attachToRoot)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        setUpClickListener()
    }

    private fun setUpClickListener() = with(binding) {
        imageViewBack.setOnClickListener {
            navigator.goBack()
        }

        imageViewPassword.setOnClickListener {
            showHidePassword(imageViewPassword)
        }

        imageViewConfirmPassword.setOnClickListener {
            showHideConfirmPassword(imageViewConfirmPassword)
        }

        buttonUpdate.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_password)).check()

            validator.submit(editTextConfirmPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_confirm_password))
                .matchString(editTextPassword.trimmedText)
                .errorMessage(getString(R.string.validation_password_mismatch)).check()

            callResetPasswordAPI()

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

    private fun showHideConfirmPassword(view: View) = with(binding) {
        if (view.id == R.id.imageViewConfirmPassword) {
            if (editTextConfirmPassword.transformationMethod.equals(
                    PasswordTransformationMethod.getInstance()
                )
            ) {
                editTextConfirmPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
                editTextConfirmPassword.setSelection(
                    editTextConfirmPassword.text?.length ?: 0
                )
                (view as AppCompatImageView).setImageResource(R.drawable.ic_password_show)
            } else {
                (view as AppCompatImageView).setImageResource(R.drawable.ic_password_hide)
                editTextConfirmPassword.transformationMethod =
                    PasswordTransformationMethod.getInstance()
                editTextConfirmPassword.setSelection(
                    editTextConfirmPassword.text?.length ?: 0
                )
            }
        }
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    private fun callResetPasswordAPI() = with(binding) {
        showLoader()
        loginViewModel.resetPassword(
            SignUpRequest(
                newPassword = editTextConfirmPassword.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.resetPasswordLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    val successBottomSheet = SuccessBottomSheet{}
                    val bundle = Bundle()
                    bundle.putBoolean("isSignUp", false)
                    successBottomSheet.arguments = bundle
                    successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }
}