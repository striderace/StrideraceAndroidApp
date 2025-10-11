package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class AdminBankDetailsResponse(

    @SerializedName("bank_name") var bankName: String? = null,
    @SerializedName("account_number") var accountNumber: String? = null,
    @SerializedName("account_holder_name") var accountHolderName: String? = null,
    @SerializedName("iban_number") var ibanNumber: String? = null,
    @SerializedName("bkash") var bkash: String? = null,
    @SerializedName("nagad") var nagad: String? = null,
    @SerializedName("usdt") var usdt: String? = null,
    @SerializedName("btc") var btc: String? = null,
    @SerializedName("eth") var eth: String? = null,
    @SerializedName("today_price") var todayPrice: Float? = null,

)