package com.walkearn.ui.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.databinding.MySubscriptionDialogBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.SubscriptionDetailsAdapter
import com.walkearn.utils.EndlessRecyclerViewScrollListener
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.show
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MySubscriptionsBottomSheet : BaseFragment<MySubscriptionDialogBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private var page = 1
    private var isLoading: Boolean = false

    private val subscriptionDetailsAdapter by lazy {
        SubscriptionDetailsAdapter()
    }

    private val recyclerViewScrollListener by lazy {
        object : EndlessRecyclerViewScrollListener(
            binding.recyclerViewSubscriptionHistory.layoutManager as LinearLayoutManager, page
        ) {
            override fun onLoadMore(
                page: Int,
                totalItemsCount: Int,
                view: RecyclerView?,
            ) {
                if (!isLoading) {
                    this@MySubscriptionsBottomSheet.page = page
                    callGetUserSubscriptionDetailsAPI()
                }
            }
        }
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): MySubscriptionDialogBinding {
        return MySubscriptionDialogBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        callGetUserSubscriptionDetailsAPI()
        setUpRecyclerView()
        setUpData()
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back).setToolbarTitle("Subscription Details")
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    private fun callGetUserSubscriptionDetailsAPI() {
        loginViewModel.getUserSubDetails(
            SignUpRequest(
                page = this@MySubscriptionsBottomSheet.page.toString()
            )
        )
    }

    private fun setUpRecyclerView() = with(binding) {
        recyclerViewSubscriptionHistory.apply {
            adapter = subscriptionDetailsAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            addOnScrollListener(recyclerViewScrollListener)
        }
    }

    private fun setUpData() = with(binding) {
        //
    }

    private fun observeLiveData() {
        loginViewModel.getUserSubDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    isLoading = false
                    responseBody.data?.let {
                        binding.textViewNoDataFound.hide()
                        subscriptionDetailsAdapter.setItems(it, page)
                    }
                }

                URLFactory.StatusCode.CODE_NO_DATA -> {
                    hideLoader()
                    isLoading = true
                    if (page == 1) {
                        subscriptionDetailsAdapter.clearAllItem()
                        binding.textViewNoDataFound.show()
                        binding.textViewNoDataFound.text = responseBody.message
                    }
                }

                else -> {
                    hideLoader()
                    isLoading = true
                    if (page == 1) {
                        subscriptionDetailsAdapter.clearAllItem()
                        binding.textViewNoDataFound.show()
                        binding.textViewNoDataFound.text = responseBody.message
                    }
                }
            }
        })
    }
}