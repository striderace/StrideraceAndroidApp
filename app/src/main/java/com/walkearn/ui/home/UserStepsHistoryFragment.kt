package com.walkearn.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.UserStepsFragmentBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.UserStepsHistoryAdapter
import com.walkearn.utils.EndlessRecyclerViewScrollListener
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.show
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UserStepsHistoryFragment : BaseFragment<UserStepsFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private var page = 1
    private var isLoading: Boolean = false

    private val userStepsHistoryAdapter by lazy {
        UserStepsHistoryAdapter()
    }

    private val recyclerViewScrollListener by lazy {
        object : EndlessRecyclerViewScrollListener(
            binding.recyclerViewStepHistory.layoutManager as LinearLayoutManager, page
        ) {
            override fun onLoadMore(
                page: Int,
                totalItemsCount: Int,
                view: RecyclerView?,
            ) {
                if (!isLoading) {
                    this@UserStepsHistoryFragment.page = page
                    callGetStepsHistoryApi()
                }
            }
        }
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): UserStepsFragmentBinding {
        return UserStepsFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        callGetStepsHistoryApi()
        setUpRecyclerView()
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back).setToolbarTitle("Steps History")
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    private fun callGetStepsHistoryApi() {
        showLoader()
        loginViewModel.getUserStep(
            SignUpRequest(
                page = this@UserStepsHistoryFragment.page.toString()
            )
        )
    }

    private fun setUpRecyclerView() = with(binding) {
        recyclerViewStepHistory.apply {
            adapter = userStepsHistoryAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            addOnScrollListener(recyclerViewScrollListener)
        }
    }

    private fun observeLiveData() {
        loginViewModel.getUserStepsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    isLoading = false
                    responseBody.data?.let {
                        binding.textViewNoDataFound.hide()
                        userStepsHistoryAdapter.setItems(it, page)
                    }
                }

                URLFactory.StatusCode.CODE_NO_DATA -> {
                    hideLoader()
                    isLoading = true
                    if (page == 1) {
                        userStepsHistoryAdapter.clearAllItem()
                        binding.textViewNoDataFound.show()
                        binding.textViewNoDataFound.text = responseBody.message
                    }
                }

                else -> {
                    hideLoader()
                    isLoading = true
                    if (page == 1) {
                        userStepsHistoryAdapter.clearAllItem()
                        binding.textViewNoDataFound.show()
                        binding.textViewNoDataFound.text = responseBody.message
                    }
                }
            }
        })
    }
}