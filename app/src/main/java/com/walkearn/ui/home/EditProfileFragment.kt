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
import com.google.gson.Gson
import com.nishith.mediapicker.fileselector.MediaSelectHelper
import com.nishith.mediapicker.fileselector.MediaSelector
import com.walkearn.R
import com.walkearn.data.pojo.CountryCode
import com.walkearn.databinding.EditProfileFragmentBinding
import com.walkearn.exception.ApplicationException
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.manager.ActivityStarter
import com.walkearn.utils.countrycode.fragment.CountryCodeFragment
import com.walkearn.utils.extension.loadImageFromServerAny
import dagger.hilt.android.AndroidEntryPoint
import java.nio.charset.Charset
import java.util.Locale

@AndroidEntryPoint
class EditProfileFragment : BaseFragment<EditProfileFragmentBinding>() {

    private var countryCode = "+91"
    private var countrySortName = "IN"
    private var gson: Gson? = null
    private lateinit var mediaSelectHelper: MediaSelectHelper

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
    }

    override fun bindData() {
        setUpData()
        setUpCountryCode()
        setClickListener()
        setImagePicker()
    }

    private fun setUpData() = with(binding) {
        editTextFullName.setText(String.format("%s", "John Doe"))
        editTextEmail.setText(String.format("%s", "john@gmail.com"))
        editTextMobile.setText(String.format("%s", "9632587410"))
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
            mediaSelectHelper.selectOptionsForImagePicker(
                true, cropType = MediaSelectHelper.Constant.CROP_SQUARE
            )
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

            navigator.goBack()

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
                    imageViewUserProfile.loadImageFromServerAny(it)
                }
            }

            override fun onUpdatedStorageMedia(
                storageAccess: String,
                canSelectMultipleImages: Boolean,
                canSelectMultipleVideos: Boolean,
                selectFilter: String,
                mediaPath: String
            ) {
                super.onUpdatedStorageMedia(
                    storageAccess,
                    canSelectMultipleImages,
                    canSelectMultipleVideos,
                    selectFilter,
                    mediaPath
                )
                imageViewUserProfile.loadImageFromServerAny(mediaPath)
            }
        }, childFragmentManager)
    }
}