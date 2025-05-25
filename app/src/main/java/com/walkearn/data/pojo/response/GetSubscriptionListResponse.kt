package com.walkearn.data.pojo.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class GetSubscriptionListResponse(

    @SerializedName("id") var id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("price") var price: Float? = null,
    @SerializedName("percentage") var percentage: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,
    @SerializedName("updatedtime") var updatedtime: String? = null,
    var isSelected: Boolean = false
) : Parcelable