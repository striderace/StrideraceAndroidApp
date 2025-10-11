package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class GetUserStepsHistoryResponse(

    @SerializedName("daily_step") var dailyStep: String? = null,
    @SerializedName("date") var date: String? = null

)