package com.walkearn.ui.home

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telephony.TelephonyManager
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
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
import com.walkearn.databinding.VerifyIdentityFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.manager.ActivityStarter
import com.walkearn.utils.Formatter
import com.walkearn.utils.countrycode.fragment.CountryCodeFragment
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.loadImageFromServerAny
import com.walkearn.utils.extension.show
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class VerifyIdentityFragment : BaseFragment<VerifyIdentityFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private var countryCode = "+91"
    private var countrySortName = "IN"
    private var countryName = "India"
    private var gson: Gson? = null
    private lateinit var mediaSelectHelper: MediaSelectHelper
    private var selectDocImage: String? = null
    private var selectDocBack: String? = null
    private var selectedLivePhoto: String? = null
    private var isFrontImage: Boolean = false
    private var isLivePhoto: Boolean = false
    private var signUpRequest = SignUpRequest()

    @Inject
    lateinit var s3Manager: S3Manager

    companion object {
        const val IS_KYC_FAILED = "isKycFailed"

        fun createBundle(kycFailed: String) = bundleOf(IS_KYC_FAILED to kycFailed)
    }

    private val getIsKycFailed by lazy {
        arguments?.getString(IS_KYC_FAILED)
    }

    private val getContent =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    countryCode = result?.data?.getStringExtra("code").toString()
                    countrySortName =
                        result.data?.getStringExtra("flag")?.lowercase(Locale.ENGLISH).toString()
                    countryName = result.data?.getStringExtra("name").toString()
                    binding.editTextCountryCode.setText(countryCode)
                    binding.editTextCountry.setText(countryName)
                }
            }
        }

    private val cal = Calendar.getInstance()
    private val dateSetListener =
        DatePickerDialog.OnDateSetListener { view, year, monthOfYear, dayOfMonth ->
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, monthOfYear)
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)

            val myFormat = "dd MMM yyyy"
            val sdf = SimpleDateFormat(myFormat, Locale.US)
            binding.editTextDateOfBirth.setText(sdf.format(cal.time))
            binding.editTextDateOfBirth.setText(
                Formatter.format(
                    sdf.format(cal.time), Formatter.DD_MMM_YYYY, Formatter.YYYY_MM_DD
                )?.uppercase()
            )
        }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): VerifyIdentityFragmentBinding {
        return VerifyIdentityFragmentBinding.inflate(layoutInflater)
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
        if (getIsKycFailed.toString().isEmpty()) {
            textViewKYCReject.hide()
        } else {
            textViewKYCReject.show()
            textViewKYCReject.text = String.format("KYC Failed: %s",getIsKycFailed.toString())
        }
    }

    private fun setUpCountryCode() = with(binding) {
        getUserCountry()?.let {
            findCountryCode(it.uppercase(Locale.US))?.let { coutryCode ->
                countryCode = coutryCode.callingCode ?: "+91"
                countrySortName = it.uppercase(Locale.US)
                editTextCountryCode.setText(countryCode)
                editTextCountry.setText(countryName)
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

        buttonSubmit.setOnClickListener {
            validate()
        }

        imageViewLivePhoto.setOnClickListener {
            isLivePhoto = true
            isFrontImage = false
            mediaSelectHelper.openCameraPictureIntent(false, cropType = CROP_SQUARE)
        }

        imageViewDocument.setOnClickListener {
            isFrontImage = true
            isLivePhoto = false
            mediaSelectHelper.canSelectMultipleImages(false)
            mediaSelectHelper.selectOptionsForImagePicker(false)
        }

        imageViewDocumentBack.setOnClickListener {
            isFrontImage = false
            isLivePhoto = false
            mediaSelectHelper.canSelectMultipleImages(false)
            mediaSelectHelper.selectOptionsForImagePicker(false)
        }

        editTextDateOfBirth.setOnClickListener {
            val dialog = DatePickerDialog(
                requireContext(),
                dateSetListener,
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.maxDate = Calendar.getInstance().timeInMillis
            dialog.show()/*DialogUtils.getDatePickerDialog(
                requireContext()
            ) { formattedDate, _ ->
                editTextDateOfBirth.setText(
                    Formatter.format(
                        formattedDate, Formatter.DD_MMM_YYYY, Formatter.YYYY_MM_DD
                    )?.uppercase()
                )
            }.show(childFragmentManager, "")*/
        }
    }

    private fun validate() = with(binding) {
        try {
            validator.submit(editTextFullName).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_full_name))
                .checkMinDigits(3)
                .errorMessage(getString(R.string.validation_please_enter_valid_full_name)).check()

            validator.submit(editTextMobile).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_mobile_number))
                .checkMinDigits(8)
                .errorMessage(getString(R.string.validation_please_enter_valid_mobile_number))
                .check()

            validator.submit(editTextCountry).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_country)).check()

            validator.submit(editTextAddress).checkEmpty()
                .errorMessage(getString(R.string.validation_please_enter_address)).check()

            validator.submit(editTextDateOfBirth).checkEmpty()
                .errorMessage(getString(R.string.validation_please_select_date_of_birth)).check()

            if (selectedLivePhoto.isNullOrEmpty()) {
                throw ApplicationException(getString(R.string.validation_please_upload_live_photo))
            }

            if (selectDocImage.isNullOrEmpty()) {
                throw ApplicationException(getString(R.string.validation_please_upload_front_id_proof))
            }

            if (selectDocBack.isNullOrEmpty()) {
                throw ApplicationException(getString(R.string.validation_please_upload_back_id_proof))
            }

            uploadLivePhoto()

        } catch (exception: ApplicationException) {
            showErrorMessage(exception.message)
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_verify_your_identity))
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
                    when {
                        isLivePhoto -> {
                            selectedLivePhoto = it
                            imageViewAddLivePhoto.hide()
                            imageViewLivePhoto.loadImageFromServerAny(it)
                        }

                        isFrontImage -> {
                            selectDocImage = it
                            imageViewAdd.hide()
                            imageViewDocument.loadImageFromServerAny(it)
                        }

                        else -> {
                            selectDocBack = it
                            imageViewAddBack.hide()
                            imageViewDocumentBack.loadImageFromServerAny(it)
                        }
                    }
                }
            }
        }, childFragmentManager)
    }

    private fun uploadLivePhoto() {
        showLoader()
        selectedLivePhoto?.let {
            s3Manager.uploadFile(
                file = File(it),
                directory = "user",
                s3SingleTransferListener = object : S3SingleTransferListener {
                    override fun onCompleted(fileName: String) {
                        signUpRequest.selfie = fileName
                        uploadKycDocument()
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
            uploadKycDocument()
        }
    }

    private fun uploadKycDocument() {
        selectDocImage?.let {
            s3Manager.uploadFile(
                file = File(it),
                directory = "user",
                s3SingleTransferListener = object : S3SingleTransferListener {
                    override fun onCompleted(fileName: String) {
                        signUpRequest.uploadKycDoc = fileName
                        uploadBackKycDocument()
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
            uploadBackKycDocument()
        }
    }

    private fun uploadBackKycDocument() {
        selectDocBack?.let {
            s3Manager.uploadFile(
                file = File(it),
                directory = "user",
                s3SingleTransferListener = object : S3SingleTransferListener {
                    override fun onCompleted(fileName: String) {
                        signUpRequest.uploadDocTwo = fileName
                        callDoKycAPI()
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
            callDoKycAPI()
        }
    }

    private fun callDoKycAPI() = with(binding) {
        signUpRequest.fullName = editTextFullName.trimmedText
        signUpRequest.countryCode = editTextCountryCode.trimmedText
        signUpRequest.phone = editTextMobile.trimmedText
        signUpRequest.country = editTextCountry.trimmedText
        signUpRequest.address = editTextAddress.trimmedText
        signUpRequest.dob = editTextDateOfBirth.trimmedText
        loginViewModel.doKyc(signUpRequest)
    }

    private fun observeLiveData() {
        loginViewModel.doKycLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("kycSuccess", responseBody.message)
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