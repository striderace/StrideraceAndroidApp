package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class WithDrawListResponse(

    @SerializedName("id") var id: String? = null,
    @SerializedName("user_id") var userId: String? = null,
    @SerializedName("amount") var amount: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,
    @SerializedName("updatetime") var updatetime: String? = null,
    @SerializedName("fullname") var fullname: String? = null,
    @SerializedName("phone") var phone: String? = null,
    @SerializedName("email") var email: String? = null

)