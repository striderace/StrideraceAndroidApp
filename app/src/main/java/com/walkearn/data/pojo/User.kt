package com.walkearn.data.pojo

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("id") var id: String? = null,
    @SerializedName("fullname") var fullname: String? = null,
    @SerializedName("country_code") var countryCode: String? = null,
    @SerializedName("phone") var phone: String? = null,
    @SerializedName("email") var email: String? = null,
    @SerializedName("password") var password: String? = null,
    @SerializedName("profile_image") var profileImage: String? = null,
    @SerializedName("latitude") var latitude: String? = null,
    @SerializedName("longitude") var longitude: String? = null,
    @SerializedName("percentage") var percentage: String? = null,
    @SerializedName("earning") var earning: Float? = null,
    @SerializedName("login") var login: String? = null,
    @SerializedName("last_login") var lastLogin: String? = null,
    @SerializedName("referral_code") var referralCode: String? = null,
    @SerializedName("referral_id") var referralId: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,
    @SerializedName("updatetime") var updatetime: String? = null,
    @SerializedName("token") var token: String? = null,
    @SerializedName("language") var language: String? = null,
    @SerializedName("device_id") var deviceId: String? = null,
    @SerializedName("device_type") var deviceType: String? = null,
    @SerializedName("bank_name") var bankName: String? = null,
    @SerializedName("account_number") var accountNumber: String? = null,
    @SerializedName("account_holder_name") var accountHolderName: String? = null,
    @SerializedName("iban_number") var ibanNumber: String? = null,
    @SerializedName("nagad") var nagad: String? = null,
    @SerializedName("bkash") var bkash: String? = null,
    @SerializedName("is_subscription") var isSubscription: String? = null,
    @SerializedName("is_kyc") var isKyc: String? = null
)