package com.walkearn.ui.auth.fragment

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import com.walkearn.databinding.AuthOtpVerificationFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class OTPVerificationFragment : BaseFragment<AuthOtpVerificationFragmentBinding>() {

    private lateinit var countDownTimer: CountDownTimer

    companion object {
        const val IS_FROM_SIGNUP = "isFromSignUp"

        fun createBundle(isFromSignUp: Boolean) = bundleOf(IS_FROM_SIGNUP to isFromSignUp)
    }

    private val getIsFromSignUp by lazy {
        arguments?.getBoolean(IS_FROM_SIGNUP)
    }

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean,
    ): AuthOtpVerificationFragmentBinding {
        return AuthOtpVerificationFragmentBinding.inflate(inflater, container, attachToRoot)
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
        countDownTimer = object : CountDownTimer(20000, 1000) {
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
            startTimer()
        }

        btnVerify.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        hideKeyBoard()
        if (otpView.trimmedText.isEmpty() || otpView.trimmedText.length < 6) {
            showErrorMessage("Please enter OTP")
        } else {
            if (getIsFromSignUp == true) {
                val successBottomSheet = SuccessBottomSheet()
                val bundle = Bundle()
                bundle.putBoolean("isSignUp", true)
                successBottomSheet.arguments = bundle
                successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
            } else {
                navigator.load(CreatePasswordFragment::class.java).replace(false)
            }
        }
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