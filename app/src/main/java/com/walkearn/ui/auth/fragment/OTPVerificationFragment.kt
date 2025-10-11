package com.walkearn.ui.auth.fragment

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.AuthOtpVerificationFragmentBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@Suppress("DEPRECATION")
@AndroidEntryPoint
class OTPVerificationFragment : BaseFragment<AuthOtpVerificationFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()
    private lateinit var countDownTimer: CountDownTimer
    private var resendOtp: String? = null

    companion object {
        const val IS_FROM_SIGNUP = "isFromSignUp"
        const val OTP = "otp"
        const val SIGN_UP_REQUEST = "signUpRequest"
        const val EMAIL = "email"

        fun createBundle(
            isFromSignUp: Boolean,
            otp: String? = null,
            signUpRequest: SignUpRequest? = null,
            email: String? = null
        ) = bundleOf(
            IS_FROM_SIGNUP to isFromSignUp,
            OTP to otp,
            SIGN_UP_REQUEST to signUpRequest,
            EMAIL to email
        )
    }

    private val getIsFromSignUp by lazy {
        arguments?.getBoolean(IS_FROM_SIGNUP)
    }

    private val getOtp by lazy {
        arguments?.getString(OTP)
    }

    private val getEmail by lazy {
        arguments?.getString(EMAIL)
    }

    private val getSignUpRequest by lazy {
        arguments?.getParcelable<SignUpRequest>(SIGN_UP_REQUEST)
    }

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean,
    ): AuthOtpVerificationFragmentBinding {
        return AuthOtpVerificationFragmentBinding.inflate(inflater, container, attachToRoot)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        startTimer()
        setUpClickListener()
    }

    private fun startTimer() {
        binding.textViewTimer.visibility = View.VISIBLE
        binding.textViewResendCode.visibility = View.INVISIBLE
        makeObj().start()
    }

    private fun makeObj(): CountDownTimer {
        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val message =
                    "00:${String.format(Locale.ENGLISH, "%02d", (millisUntilFinished / 1000) % 60)}"
                binding.textViewTimer.text = message
            }

            override fun onFinish() {
                binding.textViewTimer.visibility = View.INVISIBLE
                binding.textViewResendCode.visibility = View.VISIBLE
            }
        }
        return countDownTimer
    }

    private fun setUpClickListener() = with(binding) {
        imageViewBack.setOnClickListener {
            navigator.goBack()
        }

        otpView.setOtpCompletionListener {
            hideKeyBoard()
        }

        textViewResendCode.setOnClickListener {
            callSendOTPAPI()
        }

        btnVerify.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        hideKeyBoard()
        if (otpView.trimmedText.isEmpty() || otpView.trimmedText.length < 4) {
            showErrorMessage(getString(R.string.validation_please_enter_otp))
        } else {
            if (getIsFromSignUp == true) {
                if (otpView.trimmedText == getOtp || otpView.trimmedText == resendOtp) {
                    callSignUpAPI()
                } else {
                    showErrorMessage(getString(R.string.validation_please_enter_valid_otp))
                }
            } else {
                if (otpView.trimmedText == getOtp || otpView.trimmedText == resendOtp) {
                    navigator.load(CreatePasswordFragment::class.java).replace(false)
                } else {
                    showErrorMessage(getString(R.string.validation_please_enter_valid_otp))
                }
            }
        }
    }

    private fun callSignUpAPI() {
        showLoader()
        loginViewModel.signUp(
            SignUpRequest(
                fullName = getSignUpRequest?.fullName,
                email = getSignUpRequest?.email,
                countryCode = getSignUpRequest?.countryCode,
                phone = getSignUpRequest?.phone,
                password = getSignUpRequest?.password,
                deviceType = getSignUpRequest?.deviceType,
                deviceId = getSignUpRequest?.deviceId,
                referralCode = getSignUpRequest?.referralCode,
                nationalId = getSignUpRequest?.nationalId
            )
        )
    }

    private fun callSendOTPAPI() {
        showLoader()
        loginViewModel.sendEmail(
            SignUpRequest(
                email = if (getIsFromSignUp == true) getSignUpRequest?.email else getEmail
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.signUpLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                        session.user = it
                        session.userSession = it.token.toString()
                        val successBottomSheet = SuccessBottomSheet{}
                        val bundle = Bundle()
                        bundle.putBoolean("isSignUp", true)
                        successBottomSheet.arguments = bundle
                        successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })

        loginViewModel.sendEmailLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                    }
                }

                URLFactory.StatusCode.CODE_OTP_SEND -> {
                    responseBody.data?.let {
                        hideLoader()
                        resendOtp = it.otp.toString()
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer.cancel()
    }
}