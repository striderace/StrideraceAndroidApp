package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class GetSubByAmountResponse(

    @SerializedName("id") var id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("price") var price: String? = null,
    @SerializedName("price_end") var priceEnd: String? = null,
    @SerializedName("percentage") var percentage: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,
    @SerializedName("updatedtime") var updatedtime: String? = null,
    @SerializedName("is_free") var isFree: String? = null,
    @SerializedName("month") var month: String? = null,
    @SerializedName("daily_earn") var dailyEarn: Float? = null

)