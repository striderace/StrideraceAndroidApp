package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class SubscriptionTypeResponse(

    @SerializedName("subscriptionType") var subscriptionType: String? = null,

    @SerializedName("subscriptionAmount") var subscriptionAmount: String? = null,

    @SerializedName("subscriptionPercentage") var subscriptionPercentage: String? = null,

    var isSelected: Boolean = false
)