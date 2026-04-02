package com.walkearn.data

import okhttp3.HttpUrl

object URLFactory {

    private const val IS_LOCAL = true
    //private const val SCHEME = "https"
    //http://striderace.com:8088/api/v1/general/get_keys_list
    private const val SCHEME = "http"
    //private val HOST = if (IS_LOCAL) "admin.globalbusinesspartnerss.com" else "skkyn.com"
    private val HOST = if (IS_LOCAL) "striderace.com" else "skkyn.com"
    private val API_PATH = if (IS_LOCAL) "api/v1/" else "websitedata/api/v2/"
    private val PORT = if (IS_LOCAL) 8088 else 8088

    /*fun provideHttpUrl(): HttpUrl {
        return HttpUrl.Builder().scheme(SCHEME).host(HOST).port(PORT).addPathSegments(API_PATH)
            .build()
    }*/

    fun provideHttpUrl(): HttpUrl {
        return HttpUrl.Builder().scheme(SCHEME).host(HOST).port(PORT).addPathSegments(API_PATH)
            .build()
    }

    object StatusCode {
        const val CODE_FAILED = 0
        const val CODE_SUCCESS = 1
        const val CODE_NO_DATA = 2
        const val CODE_MANAGE_AVAILABILITY = 3
        const val CODE_OTP_SEND = 4
        const val CODE_VERIFY_OTP = 5
        const val CODE_CONTACT_SUPPORT = 12
    }

    object CMS {
        const val TERMS_CONDITION = "http://striderace.com/striderace/home/terms_conditions"
        const val FAQ = "http://striderace.com:8088/api/v1/general/get_faq"
        const val ABOUT_US = "http://striderace.com/striderace/home/about_us"
        const val PRIVACY_POLICY = "http://striderace.com/striderace/home/privacy_policy"
    }

    object Method {
        const val USER = "user/"
        const val GENERAL = "general/"
        const val SUBSCRIPTION = "subscription/"
        const val GET_KEYS_LIST = "${GENERAL}get_keys_list"
        const val GET_FAQ = "${GENERAL}get_faq"

        const val GET_NOTIFICATION_LIST = "${GENERAL}notification_list"
        const val LOGIN = "${USER}login"
        const val SIGN_UP = "${USER}signup"
        const val CHECK_DUPLICATION = "${USER}check_duplication"
        const val SEND_EMAIL = "${GENERAL}send_email"
        const val FORGOT_PASSWORD = "${USER}forgot_password"
        const val RESET_PASSWORD = "${USER}reset_password"
        const val CONTACT_US = "${GENERAL}contact_us"
        const val CHANGE_PASSWORD = "${USER}change_password"
        const val LOGOUT = "${USER}logout"
        const val DELETE_ACCOUNT = "${USER}delete_account"
        const val ADD_STEPS = "${USER}add_step"
        const val EDIT_PROFILE = "${USER}edit_profile"
        const val GET_USER_DETAILS = "${USER}get_user"
        const val ADD_UPDATE_BANK = "${USER}add_update_bank"
        const val GET_TOTAL_STEP_EARN = "${USER}total_step_n_earn"
        const val GET_ADMIN_BANK_DETAILS = "${USER}get_admin_bank"
        const val DO_KYC = "${USER}do_kyc"
        const val SEND_WITHDRAW_REQUEST = "${USER}send_withdraw_request"
        const val ADD_PAYMENT_OPTION = "${USER}add_payment_option"
        const val GET_WITHDRAW_LOG = "${USER}get_withdraw_log"
        const val GET_REFERRAL_LOG = "${USER}get_referral_log"
        const val GET_USER_SUBSCRIPTION_DETAILS = "${USER}get_user_sub"
        const val GET_SUBSCRIPTION = "${SUBSCRIPTION}get_subscription"
        const val ADD_SUBSCRIPTION = "${SUBSCRIPTION}add_subscription"
        const val GET_USER_STEP_LIST = "${USER}get_user_step"

        const val GET_SUB_BY_AMOUNT = "${USER}get_sub_by_amount"
    }

}
