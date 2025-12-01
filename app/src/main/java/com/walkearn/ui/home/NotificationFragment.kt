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
import com.walkearn.databinding.NotificationFragmentBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.NotificationsAdapter
import com.walkearn.utils.EndlessRecyclerViewScrollListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NotificationFragment : BaseFragment<NotificationFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private var page = 1
    private var isLoading: Boolean = false

    private val notificationsAdapter by lazy {
        NotificationsAdapter()
    }

    private val recyclerViewScrollListener by lazy {
        object : EndlessRecyclerViewScrollListener(
            binding.recyclerView.layoutManager as LinearLayoutManager, page
        ) {
            override fun onLoadMore(
                page: Int,
                totalItemsCount: Int,
                view: RecyclerView?,
            ) {
                if (!isLoading) {
                    this@NotificationFragment.page = page
                    callGetNotificationListAPI()
                }
            }
        }
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): NotificationFragmentBinding {
        return NotificationFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        callGetNotificationListAPI()
        setAdapter()
    }

    private fun callGetNotificationListAPI() {
        showLoader()
        loginViewModel.getNotification(
            SignUpRequest(
                page = this@NotificationFragment.page.toString()
            )
        )
    }

    private fun setAdapter() = with(binding) {
        recyclerView.apply {
            adapter = notificationsAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            addOnScrollListener(recyclerViewScrollListener)
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_notifications))
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    private fun observeLiveData() {
        loginViewModel.getNotificationLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    isLoading = false
                    responseBody.data?.let {
                        notificationsAdapter.setItems(it, page)
                    }
                }

                URLFactory.StatusCode.CODE_NO_DATA -> {
                    isLoading = true
                    if (page == 1) {
                        notificationsAdapter.clearAllItem()
                        notificationsAdapter.errorMessage = responseBody.message
                    }
                }

                else -> {
                    hideLoader()
                    isLoading = true
                    if (page == 1) {
                        notificationsAdapter.clearAllItem()
                        notificationsAdapter.errorMessage = responseBody.message
                    }
                }
            }
        })
    }
}