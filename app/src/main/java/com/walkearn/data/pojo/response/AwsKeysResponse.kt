package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class AwsKeysResponse(

    @SerializedName("aws_access_key_id") var awsAccessKeyId: String? = null,
    @SerializedName("aws_secret_key_id") var awsSecretKeyId: String? = null,
    @SerializedName("aws_bucket_name") var awsBucketName: String? = null,
    @SerializedName("aws_region") var awsRegion: String? = null,
    @SerializedName("aws_bucket_path") var awsBucketPath: String? = null,
    @SerializedName("aws_ios_bucket_path") var awsIosBucketPath: String? = null

)