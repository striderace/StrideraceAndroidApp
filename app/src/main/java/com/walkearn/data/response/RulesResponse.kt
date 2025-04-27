package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class RulesResponse(

    @SerializedName("title")
    var title: String? = null,

    @SerializedName("message")
    var message: String? = null,

)