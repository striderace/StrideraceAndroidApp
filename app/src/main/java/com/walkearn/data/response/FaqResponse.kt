package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class FaqResponse(

    @SerializedName("id") var id: String? = null,
    @SerializedName("question") var question: String? = null,
    @SerializedName("answer") var answer: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,
    @SerializedName("updatetime") var updatetime: String? = null
)