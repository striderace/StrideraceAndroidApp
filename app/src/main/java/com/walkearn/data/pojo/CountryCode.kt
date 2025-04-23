package com.walkearn.data.pojo

import com.google.gson.annotations.SerializedName

open class CountryCode {

    @SerializedName("name_short")
    var nameShort: String? = null

    @SerializedName("name")
    var name: String? = null

    @SerializedName("code")
    var callingCode: String? = null

    @SerializedName("tbl_country")
    var countryCodes: MutableList<CountryCode>? = null

}