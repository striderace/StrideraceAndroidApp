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
import com.walkearn.databinding.EarningBifurcationFragmentBinding
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.ReferralLogAdapter
import com.walkearn.utils.EndlessRecyclerViewScrollListener
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.getFont
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.show
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EarningBifurcationFragment : BaseFragment<EarningBifurcationFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private var page = 1
    private var isLoading: Boolean = false

    private val referralLogAdapter by lazy {
        ReferralLogAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): EarningBifurcationFragmentBinding {
        return EarningBifurcationFragmentBinding.inflate(layoutInflater)
    }

    private val recyclerViewScrollListener by lazy {
        object : EndlessRecyclerViewScrollListener(
            binding.recyclerViewReferralLog.layoutManager as LinearLayoutManager, page
        ) {
            override fun onLoadMore(
                page: Int,
                totalItemsCount: Int,
                view: RecyclerView?,
            ) {
                if (!isLoading) {
                    this@EarningBifurcationFragment.page = page
                    callGetReferralLogAPI()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        callGetReferralLogAPI()
        setUpRecyclerView()
        setUpData()
        setTextDecoration()
    }

    private fun callGetReferralLogAPI() {
        loginViewModel.getReferralLog(
            SignUpRequest(
                page = this@EarningBifurcationFragment.page.toString()
            )
        )
    }

    private fun setUpRecyclerView() = with(binding) {
        recyclerViewReferralLog.apply {
            adapter = referralLogAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
            addOnScrollListener(recyclerViewScrollListener)
        }
    }

    private fun setUpData() = with(binding) {
        val totalSteps = session.user?.earning?.minus(session.user?.referralEaning ?: 0F)
        textViewStepCountEarn.text =
            String.format("%s\nEarned from Steps", totalSteps.currencyNumberFormatter())
        textViewReferEarn.text = String.format(
            "%s\nEarned from Promocode",
            session.user?.referralEaning.currencyNumberFormatter()
        )
    }

    private fun setTextDecoration() = with(binding) {
        TextDecorator.decorate(
            textViewStepCountEarn, textViewStepCountEarn.text.toString()
        ).setTextColor(
            R.color.whiteOpacity50, "Earned from Steps"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Earned from Steps"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Earned from Steps"
        ).build()

        TextDecorator.decorate(
            textViewReferEarn, textViewReferEarn.text.toString()
        ).setTextColor(
            R.color.whiteOpacity50, "Earned from Promocode"
        ).setTypeface(
            getFont(
                R.font.golos_regular, requireContext()
            ), "Earned from Promocode"
        ).setAbsoluteSize(
            resources.getDimensionPixelSize(R.dimen._12ssp), "Earned from Promocode"
        ).build()
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back).setToolbarTitle("Earnings History")
            .setToolbarTitleColor(R.color.white).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    private fun observeLiveData() {
        loginViewModel.getReferralLogLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    hideLoader()
                    isLoading = false
                    responseBody.data?.let {
                        binding.textViewNoDataFound.hide()
                        referralLogAdapter.setItems(it, page)
                    }
                }

                URLFactory.StatusCode.CODE_NO_DATA -> {
                    isLoading = true
                    if (page == 1) {
                        referralLogAdapter.clearAllItem()
                        binding.textViewNoDataFound.show()
                        binding.textViewNoDataFound.text = responseBody.message
                    }
                }

                else -> {
                    hideLoader()
                    isLoading = true
                    if (page == 1) {
                        referralLogAdapter.clearAllItem()
                        binding.textViewNoDataFound.show()
                        binding.textViewNoDataFound.text = responseBody.message
                    }
                }
            }
        })
    }
}