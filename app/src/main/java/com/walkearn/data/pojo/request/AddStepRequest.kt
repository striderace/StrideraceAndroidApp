package com.walkearn.data.pojo.request

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class AddStepRequest(
    @SerializedName("total_step") var total_step: String? = null,

) : Parcelable