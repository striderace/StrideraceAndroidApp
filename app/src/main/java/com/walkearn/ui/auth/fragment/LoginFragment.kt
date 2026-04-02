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
import com.walkearn.data.pojo.request.LoginRequest
import com.walkearn.databinding.AuthFragmentLoginBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.activity.HomeActivity
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.manager.ActivityStarter
import com.walkearn.utils.countrycode.fragment.CountryCodeFragment
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint
import java.nio.charset.Charset
import java.util.Locale

@AndroidEntryPoint
class LoginFragment : BaseFragment<AuthFragmentLoginBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private var countryCode = "+91"
    private var countrySortName = "IN"
    private var gson: Gson? = null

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
    ): AuthFragmentLoginBinding {
        return AuthFragmentLoginBinding.inflate(inflater, container, attachToRoot)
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

        editTextCountryCode.setOnClickListener {
            hideKeyBoard()
            val intent = Intent(requireActivity(), IsolatedActivity::class.java)
            intent.putExtra(ActivityStarter.ACTIVITY_FIRST_PAGE, CountryCodeFragment::class.java)
            getContent.launch(intent)
        }
    }

    private fun validate() = with(binding) {
        try {
            /*validator.submit(editTextEmail).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_email)).checkValidEmail()
                .errorMessage(getString(R.string.validation_please_enter_valid_email)).check()*/
            validator.submit(editTextMobile).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_mobile_number))
                .checkMinDigits(8)
                .errorMessage(getString(R.string.validation_please_enter_valid_mobile_number))
                .check()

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

    private fun callLoginAPI() = with(binding) {
        showLoader()
        loginViewModel.login(
            LoginRequest(
                deviceId = session.deviceToken,
                deviceType = "A",
                countryCode = editTextCountryCode.trimmedText,
                phone = editTextMobile.trimmedText,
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