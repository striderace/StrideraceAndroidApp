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
import com.walkearn.databinding.BkashNagadFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BkashNagadFragment : BaseFragment<BkashNagadFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): BkashNagadFragmentBinding {
        return BkashNagadFragmentBinding.inflate(layoutInflater)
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
        if (session.user?.nagad.isNullOrEmpty().not()) {
            editTextNagad.setText(session.user?.nagad)
        }
        if (session.user?.bkash.isNullOrEmpty().not()) {
            editTextBkash.setText(session.user?.bkash)
        }
    }

    private fun setClickListener() = with(binding) {
        buttonUpdate.setOnClickListener {
            validate()
        }
    }

    private fun validate() = with(binding) {
        if (editTextBkash.trimmedText.isEmpty() && editTextNagad.trimmedText.isEmpty()) {
            showErrorMessage("Please add bKash or Nagad number")
        } else {
            callAddPaymentOptionAPI()
        }
    }

    private fun callAddPaymentOptionAPI() = with(binding) {
        showLoader()
        loginViewModel.addPaymentOption(
            SignUpRequest(
                nagad = editTextNagad.trimmedText, bkash = editTextBkash.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.addPaymentOptionLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("bKashNagadAddUpdateSuccess", responseBody.message)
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
            .setToolbarTitle(getString(R.string.title_bkash_or_nagad_details))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}