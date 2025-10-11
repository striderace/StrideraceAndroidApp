package com.walkearn.ui.auth.fragment

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.telephony.TelephonyManager
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.viewModels
import com.google.gson.Gson
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.CountryCode
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.AuthFragmentSignupBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.WebViewFragment
import com.walkearn.ui.manager.ActivityStarter
import com.walkearn.utils.countrycode.fragment.CountryCodeFragment
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint
import java.nio.charset.Charset
import java.util.Locale

@AndroidEntryPoint
class SignUpFragment : BaseFragment<AuthFragmentSignupBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()
    private var countryCode = "+91"
    private var countrySortName = "IN"
    private var gson: Gson? = null
    private var signUpRequest = SignUpRequest()

    private val getContent =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    countryCode = result?.data?.getStringExtra("code").toString()
                    countrySortName =
                        result.data?.getStringExtra("flag")?.lowercase(Locale.ENGLISH).toString()
                    binding.editTextCountryCode.setText(countryCode)
                }
            }
        }

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean,
    ): AuthFragmentSignupBinding {
        return AuthFragmentSignupBinding.inflate(inflater, container, attachToRoot)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gson = Gson()
        observeLiveData()
    }

    override fun bindData() {
        setUpCountryCode()
        setUpTextDecorator()
        setUpClickListener()
    }

    private fun setUpCountryCode() = with(binding) {
        getUserCountry()?.let {
            findCountryCode(it.uppercase(Locale.US))?.let { coutryCode ->
                countryCode = coutryCode.callingCode ?: "+91"
                countrySortName = it.uppercase(Locale.US)
                editTextCountryCode.setText(countryCode)
            }
        }
    }

    private fun setUpTextDecorator() = with(binding) {
        TextDecorator.decorate(
            textViewTermsConditions, textViewTermsConditions.trimmedText
        ).setTextColor(
            R.color.colorAccent,
            getString(R.string.label_terms_service),
            getString(R.string.label_privacy_policy)
        ).setTypeface(
            ResourcesCompat.getFont(requireContext(), R.font.golos_bold),
            getString(R.string.label_terms_service),
            getString(R.string.label_privacy_policy)
        ).makeTextClickable(
            false, getString(R.string.label_terms_service), getString(R.string.label_privacy_policy)
        ) { _, text ->
            if (text == getString(R.string.label_terms_service)) {
                navigator.loadActivity(
                    IsolatedActivity::class.java, WebViewFragment::class.java
                ).addBundle(
                    WebViewFragment.createBundle(
                        title = "Terms of Services", url = URLFactory.CMS.TERMS_CONDITION
                    )
                ).start()
            } else {
                navigator.loadActivity(
                    IsolatedActivity::class.java, WebViewFragment::class.java
                ).addBundle(
                    WebViewFragment.createBundle(
                        title = "Privacy Policy", url = URLFactory.CMS.PRIVACY_POLICY
                    )
                ).start()
            }
        }.setBackgroundColor(
            android.R.color.black,
            getString(R.string.label_terms_service),
            getString(R.string.label_privacy_policy)
        ).build()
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

        editTextCountryCode.setOnClickListener {
            hideKeyBoard()
            val intent = Intent(requireActivity(), IsolatedActivity::class.java)
            intent.putExtra(ActivityStarter.ACTIVITY_FIRST_PAGE, CountryCodeFragment::class.java)
            getContent.launch(intent)
        }

        buttonCreate.setOnClickListener {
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

            validator.submit(editTextMobile).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_mobile_number))
                .checkMinDigits(8)
                .errorMessage(getString(R.string.validation_please_enter_valid_mobile_number))
                .check()

            validator.submit(editTextNationalId).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_national_id_number))
                .check()

            validator.submit(editTextPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_password)).check()

            validator.submit(editTextConfirmPassword).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_confirm_password))
                .matchString(editTextPassword.trimmedText)
                .errorMessage(getString(R.string.validation_password_mismatch)).check()

            if (checkBoxTermsConditions.isChecked.not()) {
                throw ApplicationException(getString(R.string.validation_please_agree_to_terms_of_service_and_privacy_policy))
            }

            addSignUpData()
            callCheckDuplicationAPI()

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

    private fun findCountryCode(coutryId: String): CountryCode? {
        val s = loadJsonFromAsset()
        return gson?.fromJson(s.toString(), CountryCode::class.java)?.let {
            return@let it.countryCodes?.find { data -> data.nameShort == coutryId }
        }
    }

    private fun loadJsonFromAsset(): String? {
        var json: String? = null
        try {
            val temp = requireActivity().assets.open("coutryCode")
            val size = temp.available()
            val butter = ByteArray(size)
            temp.read(butter)
            temp.close()
            json = String(butter, Charset.forName("UTF-8"))
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        return json
    }

    private fun getUserCountry(): String? {
        try {
            val tm = activity?.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val simCountry = tm.simCountryIso
            if (simCountry != null && simCountry.length == 2) {
                return simCountry
            } else if (tm.phoneType != TelephonyManager.PHONE_TYPE_CDMA) {
                val networkCountry = tm.networkCountryIso
                if (networkCountry != null && networkCountry.length == 2) {
                    return networkCountry
                }
            }
        } catch (e: Exception) {
            //
        }
        return null
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    private fun addSignUpData() = with(binding) {
        signUpRequest.fullName = editTextFullName.trimmedText
        signUpRequest.email = editTextEmail.trimmedText
        signUpRequest.countryCode = editTextCountryCode.trimmedText
        signUpRequest.phone = editTextMobile.trimmedText
        signUpRequest.nationalId = editTextNationalId.trimmedText
        signUpRequest.password = editTextConfirmPassword.trimmedText
        signUpRequest.referralCode = editTextReferralCode.trimmedText
        signUpRequest.deviceType = "A"
        signUpRequest.deviceId = session.deviceToken
    }

    private fun callCheckDuplicationAPI() = with(binding) {
        showLoader()
        loginViewModel.checkDuplication(
            SignUpRequest(
                email = editTextEmail.trimmedText,
                countryCode = editTextCountryCode.trimmedText,
                phone = editTextMobile.trimmedText
            )
        )
    }

    private fun callSendOTPAPI() = with(binding) {
        loginViewModel.sendEmail(
            SignUpRequest(
                email = editTextEmail.trimmedText
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.checkDuplicationLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        callSendOTPAPI()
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
                        navigator.load(OTPVerificationFragment::class.java).setBundle(
                            OTPVerificationFragment.createBundle(
                                isFromSignUp = true,
                                otp = it.otp.toString(),
                                signUpRequest = signUpRequest
                            )
                        ).replace(true)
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