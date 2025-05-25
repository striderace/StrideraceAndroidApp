package com.walkearn.ui.home

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.ContactUsFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ContactUsFragment : BaseFragment<ContactUsFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): ContactUsFragmentBinding {
        return ContactUsFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        setUpData()
        setUpEditText()
        setClickListener()
    }

    private fun setUpData()= with(binding) {
        editTextFullName.setText(session.user?.fullname)
        editTextEmail.setText(session.user?.email)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setUpEditText() = with(binding) {
        editTextMessage.setOnTouchListener(View.OnTouchListener { v, event ->
            if (editTextMessage.hasFocus()) {
                v.parent.requestDisallowInterceptTouchEvent(true)
                when (event.action and MotionEvent.ACTION_MASK) {
                    MotionEvent.ACTION_SCROLL -> {
                        v.parent.requestDisallowInterceptTouchEvent(false)
                        return@OnTouchListener true
                    }
                }
            }
            false
        })
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    private fun setClickListener() = with(binding) {
        buttonSubmit.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextFullName).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_full_name))
                .checkMinDigits(3)
                .errorMessage(getString(R.string.validation_please_enter_valid_full_name)).check()

            validator.submit(editTextEmail).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_email)).checkValidEmail()
                .errorMessage(getString(R.string.validation_please_enter_valid_email)).check()

            validator.submit(editTextSubject).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_subject)).checkMinDigits(3)
                .errorMessage(getString(R.string.validation_please_enter_valid_subject)).check()

            validator.submit(editTextMessage).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_message)).checkMinDigits(3)
                .errorMessage(getString(R.string.validation_please_enter_valid_message)).check()

            callContactUsAPI()

        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    private fun callContactUsAPI() = with(binding) {
        showLoader()
        loginViewModel.contactUs(
            SignUpRequest(
                subject = editTextSubject.trimmedText,
                email = editTextEmail.trimmedText,
                message = editTextMessage.trimmedText,
                fullName = editTextFullName.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.contactUsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("contactSuccess", responseBody.message)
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