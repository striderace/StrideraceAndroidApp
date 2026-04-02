package com.walkearn.ui.auth.fragment

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.nishith.photopicker.fileselector.MediaSelectHelper
import com.nishith.photopicker.fileselector.MediaSelector
import com.rktech.s3manager.S3Manager
import com.rktech.s3manager.interfaces.S3SingleTransferListener
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.data.pojo.response.AdminBankDetailsResponse
import com.walkearn.data.pojo.response.GetSubscriptionListResponse
import com.walkearn.databinding.AuthAddSubscriptionFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.extension.show
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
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
        const val SUB_AMOUNT = "subAmount"
        const val SUB_ID = "subId"
        const val SUB_NAME = "subName"
        const val SUB_PER = "subPer"

        fun createBundle(
            subscriptionListResponse: GetSubscriptionListResponse,
            subAmount: String? = null,
            subId: String? = null,
            subName: String? = null,
            subPer: String? = null
        ) = bundleOf(
            SUBSCRIPTION_DATA to subscriptionListResponse,
            SUB_AMOUNT to subAmount,
            SUB_ID to subId,
            SUB_NAME to subName,
            SUB_PER to subPer
        )
    }

    private lateinit var mediaSelectHelper: MediaSelectHelper
    private var paymentSuccessImage: String? = null
    private var signUpRequest = SignUpRequest()

    private val getSubscriptionListResponse by lazy {
        arguments?.getParcelable<GetSubscriptionListResponse>(SUBSCRIPTION_DATA)
    }

    private val getSubAmount by lazy {
        arguments?.getString(SUB_AMOUNT)
    }

    private val getSubId by lazy {
        arguments?.getString(SUB_ID)
    }

    private val getSubName by lazy {
        arguments?.getString(SUB_NAME)
    }

    private val getSubPer by lazy {
        arguments?.getString(SUB_PER)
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
        textViewSubscriptionName.text = String.format("Name: %s", getSubName)
        textViewSubscriptionPrice.text = String.format("Amount: %s", getSubAmount)
        textViewSubscriptionPercentage.text = String.format("Return Percentage: %s", "$getSubPer%")
    }

    private fun setUpAPIData(it: AdminBankDetailsResponse) = with(binding) {
        if (it.todayPrice.toString().isEmpty().not()) textViewCoins.text =
            it.todayPrice.currencyNumberFormatter() else textViewCoins.text =
            String.format("%s", "BDT 0.0")

        if (it.accountNumber.isNullOrEmpty() || it.bankName.isNullOrEmpty() || it.ibanNumber.isNullOrEmpty()) {
            textViewBankDetails.hide()
            textViewBankName.hide()
            textViewAccountNumber.hide()
            textViewIFSC.hide()
        } else {
            textViewBankDetails.show()
            textViewBankName.show()
            textViewAccountNumber.show()
            textViewIFSC.show()
            textViewBankName.text = String.format("Bank Name: %s", it.bankName)
            textViewAccountNumber.text = String.format("Account Number: %s", it.accountNumber)
            textViewIFSC.text = String.format("SWIFT Code: %s", it.ibanNumber)
        }

        if (it.bkash.isNullOrEmpty()) {
            textViewBkashDetails.hide()
            textViewBkashOrNagad.hide()
        } else {
            textViewBkashDetails.show()
            textViewBkashOrNagad.show()
            textViewBkashDetails.text = it.bkash.toString()
        }

        if (it.nagad.isNullOrEmpty()) {
            textViewNagad.hide()
            textViewNagadDetails.hide()
        } else {
            textViewNagad.show()
            textViewNagadDetails.show()
            textViewNagadDetails.text = it.nagad.toString()
        }

        if (it.usdt.isNullOrEmpty()) {
            textViewUSDT.hide()
        } else {
            textViewUSDT.show()
            textViewUSDT.text = String.format("USDT (TRC 20):\n%s", it.usdt)
            TextDecorator.decorate(
                textViewUSDT, textViewUSDT.trimmedText
            ).setTextColor(R.color.white, "USDT (TRC 20):").build()
        }

        if (it.btc.isNullOrEmpty()) {
            textViewBTC.hide()
        } else {
            textViewBTC.show()
            textViewBTC.text = String.format("BTC:\n%s", it.btc)
            TextDecorator.decorate(
                textViewBTC, textViewBTC.trimmedText
            ).setTextColor(R.color.white, "BTC:").build()
        }

        if (it.eth.isNullOrEmpty()) {
            textViewETH.hide()
        } else {
            textViewETH.show()
            textViewETH.text = String.format("ETH:\n%s", it.eth)
            TextDecorator.decorate(
                textViewETH, textViewETH.trimmedText
            ).setTextColor(R.color.white, "ETH:").build()
        }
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
            mediaSelectHelper.selectOptionsForImagePicker(false)
        }

        textViewBkashDetails.setOnClickListener {
            val cm: ClipboardManager =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.text = textViewBkashDetails.getText()
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        textViewNagadDetails.setOnClickListener {
            val cm: ClipboardManager =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.text = textViewBkashDetails.getText()
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        textViewUSDT.setOnClickListener {
            val text = textViewUSDT.text.toString()
            val value = text.substringAfter(":").trim()
            val cm =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("USDT:", value))
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        textViewBTC.setOnClickListener {
            val text = textViewBTC.text.toString()
            val value = text.substringAfter(":").trim()
            val cm =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("BTC:", value))
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        textViewETH.setOnClickListener {
            val text = textViewETH.text.toString()
            val value = text.substringAfter(":").trim()
            val cm =
                requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("ETH:", value))
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }

    }

    private fun callGetAdminBankDetailsAPI() {
        showLoader()
        loginViewModel.getAdminBankDetails()
    }

    private fun callAddSubscriptionAPI() {
        signUpRequest.amount = getSubAmount.toString()
        signUpRequest.subscriptionId = getSubId.toString()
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
                        setUpAPIData(it)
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
        try {
            paymentSuccessImage?.let {
                s3Manager.uploadFile(
                    file = File(it),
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
        } catch (e: Exception) {
            //
        }
    }
}