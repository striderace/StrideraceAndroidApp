package com.walkearn.ui.activity

import android.os.Bundle
import android.view.View
import com.walkearn.R
import com.walkearn.databinding.HomeAcitivtyBinding
import com.walkearn.ui.base.BaseActivity
import com.walkearn.ui.home.fragment.HomeFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseActivity() {

    private lateinit var homeAcitivtyBinding: HomeAcitivtyBinding

    override fun findFragmentPlaceHolder(): Int {
        return R.id.placeHolder
    }

    override fun createViewBinding(): View {
        homeAcitivtyBinding = HomeAcitivtyBinding.inflate(layoutInflater)
        return homeAcitivtyBinding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setUpToolbar()
        load(HomeFragment::class.java).replace(false)
    }

    private fun setUpToolbar() = with(homeAcitivtyBinding) {
        setToolbar(customToolbar)
        showToolbar(false)
    }

}