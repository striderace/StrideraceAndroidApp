package com.walkearn.ui.activity

import android.util.Log
import org.json.JSONObject

object Logger {
    fun logError(tag: String, message: String, throwable: Throwable? = null) {
        Log.e(tag, message, throwable)
        sendToServer(tag, message, throwable)
    }

    private fun sendToServer(tag: String, message: String, throwable: Throwable?) {
        val logData = JSONObject().apply {
            put("tag", tag)
            put("message", message)
            put("stackTrace", throwable?.stackTraceToString())
            put("timestamp", System.currentTimeMillis())
        }

        // Send this JSON to your backend using Retrofit/OkHttp
    }
}