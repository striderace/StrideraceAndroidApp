package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class ForgotPasswordResponse(

    @SerializedName("token") var token: String? = null,
    @SerializedName("otp") var otp: String? = null

)