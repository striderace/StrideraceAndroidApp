package com.walkearn.ui.activity

import android.os.Bundle
import android.view.View
import com.walkearn.R
import com.walkearn.databinding.AuthAcitivtyBinding
import com.walkearn.ui.auth.fragment.AuthTutorialFragment
import com.walkearn.ui.base.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : BaseActivity() {

    private lateinit var authAcitivtyBinding: AuthAcitivtyBinding

    override fun findFragmentPlaceHolder(): Int {
        return R.id.placeHolder
    }

    override fun createViewBinding(): View {
        authAcitivtyBinding = AuthAcitivtyBinding.inflate(layoutInflater)
        return authAcitivtyBinding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpToolbar()
        load(AuthTutorialFragment::class.java).replace(false)
    }

    private fun setUpToolbar() = with(authAcitivtyBinding) {
        setToolbar(customToolbar)
        showToolbar(false)
    }

}