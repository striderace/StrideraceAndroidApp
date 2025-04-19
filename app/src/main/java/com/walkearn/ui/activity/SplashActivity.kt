package com.walkearn.ui.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import com.walkearn.databinding.SplashActivityBinding
import com.walkearn.ui.base.BaseActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : BaseActivity() {

    private lateinit var splashActivityBinding: SplashActivityBinding

    override fun findFragmentPlaceHolder(): Int {
        return 0
    }

    override fun createViewBinding(): View {
        splashActivityBinding = SplashActivityBinding.inflate(layoutInflater)
        return splashActivityBinding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Handler(Looper.getMainLooper()).postDelayed({
            loadActivity(AuthActivity::class.java).byFinishingAll().start()/*if (appSession.isLoggedIn == true) {
                loadActivity(HomeActivity::class.java).byFinishingAll().start()
            } else {
                loadActivity(AuthActivity::class.java).byFinishingAll().start()
            }*/
        }, 3000)
    }
}