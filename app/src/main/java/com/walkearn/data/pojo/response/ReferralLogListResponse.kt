package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class ReferralLogListResponse(

    @SerializedName("amount") var amount: String? = null,
    @SerializedName("per") var per: String? = null,
    @SerializedName("referral_name") var referralName: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,

)