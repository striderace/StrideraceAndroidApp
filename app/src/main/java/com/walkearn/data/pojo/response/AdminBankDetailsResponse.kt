package com.walkearn.data.pojo.response

import com.google.gson.annotations.SerializedName

data class AdminBankDetailsResponse(

    @SerializedName("bank_name") var bankName: String? = null,
    @SerializedName("account_number") var accountNumber: String? = null,
    @SerializedName("account_holder_name") var accountHolderName: String? = null,
    @SerializedName("iban_number") var ibanNumber: String? = null

)