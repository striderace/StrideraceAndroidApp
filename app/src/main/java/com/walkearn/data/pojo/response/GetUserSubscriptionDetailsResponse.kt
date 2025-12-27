package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class GetUserSubscriptionDetailsResponse(

    @SerializedName("id") var id: String? = null,
    @SerializedName("user_id") var userId: String? = null,
    @SerializedName("subscription_id") var subscriptionId: String? = null,
    @SerializedName("image") var image: String? = null,
    @SerializedName("start_date") var startDate: String? = null,
    @SerializedName("end_date") var endDate: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("per") var per: String? = null,
    @SerializedName("bal") var bal: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null,
    @SerializedName("updatetime") var updatetime: String? = null,
    @SerializedName("sub_name") var subName: String? = null,
    @SerializedName("is_free") var isFree: String ?= null

)