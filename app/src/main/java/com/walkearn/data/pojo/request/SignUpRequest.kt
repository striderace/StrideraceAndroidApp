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
) : Parcelable