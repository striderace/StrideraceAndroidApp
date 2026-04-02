package com.walkearn.ui.home

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telephony.TelephonyManager
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.google.gson.Gson
import com.nishith.photopicker.fileselector.MediaSelectHelper
import com.nishith.photopicker.fileselector.MediaSelectHelper.Constant.CROP_SQUARE
import com.nishith.photopicker.fileselector.MediaSelector
import com.rktech.s3manager.S3Manager
import com.rktech.s3manager.interfaces.S3SingleTransferListener
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.CountryCode
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.EditProfileFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.manager.ActivityStarter
import com.walkearn.utils.countrycode.fragment.CountryCodeFragment
import com.walkearn.utils.extension.loadImageFromServerAnyProfile
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.nio.charset.Charset
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class EditProfileFragment : BaseFragment<EditProfileFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    @Inject
    lateinit var s3Manager: S3Manager

    private var countryCode = "+91"
    private var countrySortName = "IN"
    private var gson: Gson? = null
    private lateinit var mediaSelectHelper: MediaSelectHelper
    private var userImage: String? = null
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
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): EditProfileFragmentBinding {
        return EditProfileFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gson = Gson()
        mediaSelectHelper = MediaSelectHelper(activity as IsolatedActivity)
        observeLiveData()
    }

    override fun bindData() {
        setUpData()
        setUpCountryCode()
        setClickListener()
        setImagePicker()
    }

    private fun setUpData() = with(binding) {
        imageViewUserProfile.loadImageFromServerAnyProfile(session.user?.profileImage)
        editTextFullName.setText(session.user?.fullname)
        editTextEmail.setText(session.user?.email)
        editTextCountryCode.setText(session.user?.countryCode)
        editTextMobile.setText(session.user?.phone)
        editTextNationalId.setText(session.user?.nationalId)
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

    private fun setClickListener() = with(binding) {
        editTextCountryCode.setOnClickListener {
            hideKeyBoard()
            val intent = Intent(requireActivity(), IsolatedActivity::class.java)
            intent.putExtra(ActivityStarter.ACTIVITY_FIRST_PAGE, CountryCodeFragment::class.java)
            getContent.launch(intent)
        }

        imageViewEdit.setOnClickListener {
            mediaSelectHelper.canSelectMultipleImages(false)
            mediaSelectHelper.selectOptionsForImagePicker(false)
        }

        buttonUpdate.setOnClickListener {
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

            uploadUserImage()

        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_edit_profile))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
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

    private fun setImagePicker() = with(binding) {
        mediaSelectHelper.registerCallback(object : MediaSelector {
            override fun onImageUri(uri: Uri) {
                uri.path?.let {
                    userImage = it
                    imageViewUserProfile.loadImageFromServerAnyProfile(it)
                }
            }
        }, childFragmentManager)
    }

    private fun uploadUserImage() {
        showLoader()
        userImage?.let {
            s3Manager.uploadFile(file = File(it),
                directory = "user",
                s3SingleTransferListener = object : S3SingleTransferListener {
                    override fun onCompleted(fileName: String) {
                        signUpRequest.profileImage = fileName
                        callEditProfileAPI()
                    }

                    override fun onError(id: Int, exception: Exception?) {
                        hideLoader()
                        showMessage("Failed to upload user image. Try again.")
                    }

                    override fun onProgress(progress: Int) {
                        //
                    }

                })
        } ?: run {
            callEditProfileAPI()
        }
    }

    private fun callEditProfileAPI() = with(binding) {
        signUpRequest.fullName = editTextFullName.trimmedText
        signUpRequest.shortCode = countrySortName
        signUpRequest.countryCode = editTextCountryCode.trimmedText
        signUpRequest.phone = editTextMobile.trimmedText
        signUpRequest.email = editTextEmail.trimmedText
        signUpRequest.nationalId = editTextNationalId.trimmedText
        loginViewModel.editProfile(signUpRequest)
    }

    private fun observeLiveData() {
        loginViewModel.editProfileLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                        session.user = it
                        session.userSession = it.token.toString()
                        activity?.apply {
                            val intent = Intent()
                            intent.putExtra("editProfileSuccess", responseBody.message)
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