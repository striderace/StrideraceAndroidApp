package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class PushNotificationResponse(

    @SerializedName("id") var id: String? = null,
    @SerializedName("sender_id") var senderId: String? = null,
    @SerializedName("sender_type") var senderType: String? = null,
    @SerializedName("receiver_id") var receiverId: String? = null,
    @SerializedName("receiver_type") var receiverType: String? = null,
    @SerializedName("reference_id") var referenceId: String? = null,
    @SerializedName("others") var others: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("message") var message: String? = null,
    @SerializedName("notification_type") var notificationType: String? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("notification_for") var notificationFor: String? = null,
    @SerializedName("insertdate") var insertdate: String? = null

)