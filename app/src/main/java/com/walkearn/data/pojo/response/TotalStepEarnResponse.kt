package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class TotalStepEarnResponse(

    @SerializedName("earning") var earning: String? = null,
    @SerializedName("total_step") var totalStep: String? = null,
    @SerializedName("total_withdraw") var totalWithdraw: String? = null,

)