package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class OTPSuccessResponse(

    @SerializedName("otp") var otp: String? = null

)