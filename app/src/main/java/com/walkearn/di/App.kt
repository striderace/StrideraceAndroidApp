package com.walkearn.di

import android.app.Application
import androidx.lifecycle.MutableLiveData
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App : Application(){
    companion object {
        // Global session state
        val isSessionActive = MutableLiveData<Boolean>(false)
    }
}