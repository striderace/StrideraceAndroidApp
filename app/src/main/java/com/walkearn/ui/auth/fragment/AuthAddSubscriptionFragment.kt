package com.walkearn.ui.auth.fragment

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.nishith.photopicker.fileselector.MediaSelectHelper
import com.nishith.photopicker.fileselector.MediaSelector
import com.rktech.s3manager.S3Manager
import com.rktech.s3manager.interfaces.S3SingleTransferListener
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.data.pojo.response.GetSubscriptionListResponse
import com.walkearn.databinding.AuthAddSubscriptionFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.loadImageFromServerAny
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@Suppress("DEPRECATION")
@AndroidEntryPoint
class AuthAddSubscriptionFragment : BaseFragment<AuthAddSubscriptionFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    @Inject
    lateinit var s3Manager: S3Manager

    companion object {
        const val SUBSCRIPTION_DATA = "subscriptionData"

        fun createBundle(subscriptionListResponse: GetSubscriptionListResponse) = bundleOf(
            SUBSCRIPTION_DATA to subscriptionListResponse
        )
    }

    private lateinit var mediaSelectHelper: MediaSelectHelper
    private var paymentSuccessImage: String? = null
    private var signUpRequest = SignUpRequest()

    private val getSubscriptionListResponse by lazy {
        arguments?.getParcelable<GetSubscriptionListResponse>(SUBSCRIPTION_DATA)
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): AuthAddSubscriptionFragmentBinding {
        return AuthAddSubscriptionFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mediaSelectHelper = MediaSelectHelper(activity as IsolatedActivity)
        observeLiveData()
    }

    override fun bindData() {
        callGetAdminBankDetailsAPI()
        setUpData()
        setClickListener()
        setImagePicker()
    }

    private fun setUpData() = with(binding) {
        textViewDetails.text = getString(
            R.string.label_please_make_a_payment_of_s_to_the_account_provided_below_and_upload_the_payment_screenshot_your_subscription_will_begin_once_the_payment_is_approved_by_the_admin,
            getSubscriptionListResponse?.price.currencyNumberFormatter()
        )
    }

    private fun setClickListener() = with(binding) {
        buttonSubmit.setOnClickListener {
            if (paymentSuccessImage.isNullOrEmpty()) {
                showErrorMessage(getString(R.string.validation_please_add_payment_success_screenshot))
            } else {
                uploadPaymentScreenShot()
            }
        }

        imageViewDocument.setOnClickListener {
            mediaSelectHelper.canSelectMultipleImages(false)
            mediaSelectHelper.selectOptionsForImagePicker(true)
        }
    }

    private fun callGetAdminBankDetailsAPI() {
        showLoader()
        loginViewModel.getAdminBankDetails()
    }

    private fun callAddSubscriptionAPI() {
        signUpRequest.subscriptionId = getSubscriptionListResponse?.id.toString()
        loginViewModel.addSubscription(signUpRequest)
    }

    private fun observeLiveData() {
        loginViewModel.addSubscriptionLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    responseBody.data?.let {
                        activity?.apply {
                            val intent = Intent()
                            intent.putExtra("subscriptionSuccess", responseBody.message)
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

        loginViewModel.getAdminBankDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    responseBody.data?.let {
                        binding.textViewBankName.text = String.format("Bank Name: %s", it.bankName)
                        binding.textViewAccountNumber.text =
                            String.format("Account Number: %s", it.accountNumber)
                        binding.textViewIFSC.text = String.format("SWIFT Code: %s", it.ibanNumber)
                        binding.textViewBkashDetails.text = String.format("bKash: %s", it.bkash)
                        binding.textViewNagadDetails.text = String.format("Nagad: %s", it.nagad)
                        binding.textViewUSDT.text = String.format("USDT: %s", it.usdt)
                        binding.textViewBTC.text = String.format("USDT: %s", it.btc)
                        binding.textViewETH.text = String.format("ETH: %s", it.eth)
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
            .setToolbarTitle(getString(R.string.label_add_subscription))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    private fun setImagePicker() = with(binding) {
        mediaSelectHelper.registerCallback(object : MediaSelector {
            override fun onImageUri(uri: Uri) {
                uri.path?.let {
                    paymentSuccessImage = it
                    imageViewAdd.hide()
                    imageViewDocument.loadImageFromServerAny(it)
                }
            }
        }, childFragmentManager)
    }

    private fun uploadPaymentScreenShot() {
        showLoader()
        paymentSuccessImage?.let {
            s3Manager.uploadFile(file = File(it),
                directory = "subscription",
                s3SingleTransferListener = object : S3SingleTransferListener {
                    override fun onCompleted(fileName: String) {
                        signUpRequest.paymentSuccessImage = fileName
                        callAddSubscriptionAPI()
                    }

                    override fun onError(id: Int, exception: Exception?) {
                        hideLoader()
                        showMessage("Failed to upload screenshot. Try again.")
                    }

                    override fun onProgress(progress: Int) {
                        //
                    }

                })
        } ?: run {
            callAddSubscriptionAPI()
        }
    }
}