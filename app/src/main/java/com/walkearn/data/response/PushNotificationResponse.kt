package com.walkearn.data.response

import com.google.gson.annotations.SerializedName

data class PushNotificationResponse(

    @SerializedName("name")
    var name: String? = null,

    @SerializedName("action_id")
    var actionId: String? = null,

    @SerializedName("tag")
    var notificationTag: String? = null,

    @SerializedName("sender_type")
    var senderType: String? = null,

    @SerializedName("receiver_id")
    var receiverId: String? = null,

    @SerializedName("chat_room_id")
    var chatRoomId: String? = null,

    @SerializedName("title")
    var title: String? = null,

    @SerializedName("message")
    var message: String? = null,

    @SerializedName("sender_id")
    var senderId: String? = null,

    @SerializedName("receiver_type")
    var receiverType: String? = null,

    @SerializedName("created_at")
    var createdAt: String? = null,

    @SerializedName("status")
    var status: String? = null,

    @SerializedName("action_type")
    var actionType: String? = null,

    @SerializedName("insertdate")
    var insertdate: String? = null


)