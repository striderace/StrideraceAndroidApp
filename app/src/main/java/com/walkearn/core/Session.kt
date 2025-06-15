package com.walkearn.core

import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.response.AwsKeysResponse
import com.walkearn.data.pojo.response.GoogleKeysResponse

interface Session {

    var apiKey: String

    var userSession: String

    var userId: String

    var lastSessionDate: String

    val deviceId: String

    var deviceToken: String

    var sessionStepCount: Float

    var totalStepCountFromAPI: Int

    var user: User?

    val language: String

    var isInitial: Boolean

    var isLoggedIn: Boolean?

    var s3Credentials: AwsKeysResponse?

    var googleKeys: GoogleKeysResponse?

    fun clearSession()

    companion object {
        const val API_KEY = "api-key"
        const val USER_SESSION = "token"
        const val USER_ID = "USER_ID"
        const val LAST_SESSION_DATE = "lastSessionDate"
        const val SESSION_STEP_COUNT = "SESSION_STEP_COUNT"
        const val TOTAL_STEPS_FROM_API = "TOTAL_STEPS_FROM_API"
        const val DEVICE_TYPE = "A"
        const val LANGUAGE = "accept-language"
        const val IS_INITIAL = "isInitial"
        const val IS_LOGGED_IN = "isLoggedIn"
        const val S3_CREDENTIALS = "s3Credentials"
        const val GOOGLE_KEYS = "googleKeys"
        const val DEVICE_TOKEN = "deviceToken"
    }
}
