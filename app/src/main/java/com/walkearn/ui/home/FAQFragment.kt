package com.walkearn.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.databinding.FaqFragmentBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.FAQAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FAQFragment : BaseFragment<FaqFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private val faqAdapter by lazy {
        FAQAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): FaqFragmentBinding {
        return FaqFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        callFaqAPI()
        setAdapter()
    }

    private fun setAdapter() = with(binding) {
        recyclerView.apply {
            adapter = faqAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun callFaqAPI() {
        showLoader()
        loginViewModel.getFaq()
    }

    private fun observeLiveData() {
        loginViewModel.getFaqLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        hideLoader()
                        faqAdapter.setItems(it, 1)
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back).setToolbarTitle(getString(R.string.label_faqs))
            .setToolbarTitleColor(
                R.color.white
            ).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}