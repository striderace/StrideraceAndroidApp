package com.walkearn.core

import android.content.Context
import android.provider.Settings
import com.google.gson.Gson
import com.walkearn.data.pojo.User
import com.walkearn.data.pojo.response.AwsKeysResponse
import com.walkearn.data.pojo.response.GoogleKeysResponse
import com.walkearn.di.DiConstants
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class AppSession @Inject
constructor(
    private val appPreferences: AppPreferences,
    private val context: Context,
    @Named(DiConstants.API_KEY)
    override var apiKey: String
) : Session {

    private val gson: Gson = Gson()

    override var user: User? = null
        get() {
            if (field == null) {
                val userJSON = appPreferences.getString(USER_JSON)
                field = gson.fromJson(userJSON, User::class.java)
            }
            return field
        }
        set(value) {
            field = value
            val userJson = gson.toJson(value)
            if (userJson != null)
                appPreferences.putString(USER_JSON, userJson)
        }


    override var userSession: String
        get() = appPreferences.getString(Session.USER_SESSION)
        set(userSession) = appPreferences.putString(Session.USER_SESSION, userSession)


    override var lastSessionDate: String
        get() = appPreferences.getString(Session.LAST_SESSION_DATE)
        set(lastSessionDate) = appPreferences.putString(Session.LAST_SESSION_DATE, lastSessionDate)


    override var userId: String
        get() = appPreferences.getString(Session.USER_ID)
        set(userId) = appPreferences.putString(Session.USER_ID, userId)


    override var sessionStepCount: Float
        get() = appPreferences.getFloat(Session.SESSION_STEP_COUNT)
        set(sessionStepCount) = appPreferences.putFloat(Session.SESSION_STEP_COUNT, sessionStepCount)

    override var totalStepCountFromAPI: Int
        get() = appPreferences.getInt(Session.TOTAL_STEPS_FROM_API)
        set(totalStepCountFromAPI) = appPreferences.putInt(Session.TOTAL_STEPS_FROM_API, totalStepCountFromAPI)


    override/* open below comment after Firebase integration *///token = FirebaseInstanceId.getInstance().getToken();
    val deviceId: String
        get() {
            var token = ""
            if (token.isEmpty())
                token =
                    Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)

            return token
        }

    override var isInitial: Boolean
        get() = appPreferences.getBoolean(Session.IS_INITIAL, true)
        set(value) = appPreferences.putBoolean(Session.IS_INITIAL, value)

    override var isLoggedIn: Boolean?
        get() = appPreferences.getBoolean(Session.IS_LOGGED_IN)
        set(value) {
            value?.let { appPreferences.putBoolean(Session.IS_LOGGED_IN, it) }
        }

    override var s3Credentials: AwsKeysResponse?
        get() = appPreferences.getParcelable(
            Session.S3_CREDENTIALS, AwsKeysResponse::class.java
        )
        set(value) {
            appPreferences.putParcelable(Session.S3_CREDENTIALS, value)
        }

    override var googleKeys: GoogleKeysResponse?
        get() = appPreferences.getParcelable(
            Session.GOOGLE_KEYS, GoogleKeysResponse::class.java
        )
        set(value) {
            appPreferences.putParcelable(Session.GOOGLE_KEYS, value)
        }

    override var deviceToken: String
        get() = appPreferences.getString(Session.DEVICE_TOKEN)
        set(value) {
            appPreferences.putString(Session.DEVICE_TOKEN, value)
        }

    override//  return StringUtils.equalsIgnoreCase(appPreferences.getString(Common.LANGUAGE), "ar") ? LANGUAGE_ARABIC : LANGUAGE_ENGLISH;
    val language: String
        get() = "en"

    override fun clearSession() {
        appPreferences.clearAll()
    }

    companion object {
        const val USER_JSON = "user_json"
    }
}
