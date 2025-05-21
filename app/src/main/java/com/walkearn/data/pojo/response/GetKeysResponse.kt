package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class GetKeysResponse(

    @SerializedName("google_keys") var googleKeys: GoogleKeysResponse? = GoogleKeysResponse(),
    @SerializedName("aws_keys") var awsKeys: AwsKeysResponse? = AwsKeysResponse()

)