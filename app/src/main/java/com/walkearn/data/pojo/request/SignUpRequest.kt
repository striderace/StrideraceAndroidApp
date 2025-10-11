package com.walkearn.data.pojo.request

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class SignUpRequest(
    @SerializedName("email") var email: String? = null,

    @SerializedName("device_id") var deviceId: String? = null,

    @SerializedName("device_type") var deviceType: String? = null,

    @SerializedName("fullname") var fullName: String? = null,

    @SerializedName("profile_image") var profileImage: String? = null,

    @SerializedName("password") var password: String? = null,

    @SerializedName("country_code") var countryCode: String? = null,

    @SerializedName("phone") var phone: String? = null,

    @SerializedName("uuid") var uuid: String? = null,

    @SerializedName("os_version") var osVersion: String? = null,

    @SerializedName("version_name") var versionName: String? = null,

    @SerializedName("device_name") var deviceName: String? = null,

    @SerializedName("model_name") var modelName: String? = null,

    @SerializedName("ip") var ip: String? = null,

    @SerializedName("short_code") var shortCode: String? = null,

    @SerializedName("old_password") var oldPassword: String? = null,

    @SerializedName("new_password") var newPassword: String? = null,

    @SerializedName("subject") var subject: String? = null,

    @SerializedName("message") var message: String? = null,

    @SerializedName("bank_name") var bankName: String? = null,

    @SerializedName("account_number") var accountNumber: String? = null,

    @SerializedName("account_holder_name") var accountHolderName: String? = null,

    @SerializedName("iban_number") var ibanNumber: String? = null,

    @SerializedName("subscription_id") var subscriptionId: String? = null,

    @SerializedName("image") var paymentSuccessImage: String? = null,

    @SerializedName("country") var country: String? = null,

    @SerializedName("address") var address: String? = null,

    @SerializedName("dob") var dob: String? = null,

    @SerializedName("upload_doc") var uploadKycDoc: String? = null,

    @SerializedName("upload_doc_two") var uploadDocTwo: String ?= null,

    @SerializedName("amount") var amount: String? = null,

    @SerializedName("referral_code") var referralCode: String? = null,

    @SerializedName("nagad") var nagad: String? = null,

    @SerializedName("bkash") var bkash: String? = null,

    @SerializedName("page") var page: String? = null,

    @SerializedName("national_id") var nationalId: String? = null,

    @SerializedName("selfie") var selfie: String? = null
) : Parcelable