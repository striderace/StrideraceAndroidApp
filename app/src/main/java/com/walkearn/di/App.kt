package com.walkearn.di

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application(){
    companion object {
        // Global session state
        val isSessionActive = MutableLiveData<Boolean>(false)
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}