package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class GoogleKeysResponse(

    @SerializedName("google_key_android") var googleKeyAndroid: String? = null,
    @SerializedName("google_key_ios") var googleKeyIos: String? = null,
    @SerializedName("google_key_browser") var googleKeyBrowser: String? = null,
    @SerializedName("version_name") var versionName: String ?= null,
    @SerializedName("version_code") var versionCode: Int ?= null

)