package com.walkearn.ui.home

import android.app.Activity
import android.content.Intent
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
import com.walkearn.databinding.ChangePasswordFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChangePasswordFragment : BaseFragment<ChangePasswordFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): ChangePasswordFragmentBinding {
        return ChangePasswordFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        setClickListener()
    }

    private fun setClickListener() = with(binding) {
        imageViewCurrentPassword.setOnClickListener {
            showHideCurrentPassword(imageViewCurrentPassword)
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
            validator.submit(editTextCurrentPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_current_password)).check()

            validator.submit(editTextPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_password)).check()

            validator.submit(editTextConfirmPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_confirm_password))
                .matchString(editTextPassword.trimmedText)
                .errorMessage(getString(R.string.validation_password_mismatch)).check()

            callChangePasswordAPI()

        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_change_password))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    private fun showHideCurrentPassword(view: View) = with(binding) {
        if (view.id == R.id.imageViewCurrentPassword) {
            if (editTextCurrentPassword.transformationMethod.equals(
                    PasswordTransformationMethod.getInstance()
                )
            ) {
                editTextCurrentPassword.transformationMethod =
                    HideReturnsTransformationMethod.getInstance()
                editTextCurrentPassword.setSelection(
                    editTextCurrentPassword.text?.length ?: 0
                )
                (view as AppCompatImageView).setImageResource(R.drawable.ic_password_show)
            } else {
                (view as AppCompatImageView).setImageResource(R.drawable.ic_password_hide)
                editTextCurrentPassword.transformationMethod =
                    PasswordTransformationMethod.getInstance()
                editTextCurrentPassword.setSelection(
                    editTextCurrentPassword.text?.length ?: 0
                )
            }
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

    private fun callChangePasswordAPI() = with(binding) {
        showLoader()
        loginViewModel.changePassword(
            SignUpRequest(
                oldPassword = editTextCurrentPassword.trimmedText,
                newPassword = editTextConfirmPassword.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.changePasswordLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                        activity?.apply {
                            val intent = Intent()
                            intent.putExtra("changePasswordSuccess", "Change Password Success")
                            setResult(Activity.RESULT_OK, intent)
                            finish()
                        }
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