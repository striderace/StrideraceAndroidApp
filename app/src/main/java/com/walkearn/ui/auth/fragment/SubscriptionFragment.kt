package com.walkearn.ui.auth.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.R
import com.walkearn.data.response.HowItWorksResponse
import com.walkearn.data.response.SubscriptionTypeResponse
import com.walkearn.databinding.AuthSubscriptionFragmentBinding
import com.walkearn.ui.auth.adapter.SubscriptionFeatureAdapter
import com.walkearn.ui.auth.adapter.SubscriptionTypeAdapter
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.show
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SubscriptionFragment : BaseFragment<AuthSubscriptionFragmentBinding>() {

    companion object {
        const val IS_FROM_SIGNUP = "isFromSignUp"

        fun createBundle(isFromSignUp: Boolean) = bundleOf(IS_FROM_SIGNUP to isFromSignUp)
    }

    private val subscriptionTypeResponseList = ArrayList<SubscriptionTypeResponse>()
    private val howItWorksResponseList = ArrayList<HowItWorksResponse>()

    private val getIsFromSignUp by lazy {
        arguments?.getBoolean(IS_FROM_SIGNUP)
    }

    private val subscriptionTypeAdapter by lazy {
        SubscriptionTypeAdapter()
    }

    private val subscriptionFeatureAdapter by lazy {
        SubscriptionFeatureAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): AuthSubscriptionFragmentBinding {
        return AuthSubscriptionFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setUpRecyclerView()
        setUpData()
        setUpClickListener()
    }

    private fun setUpClickListener() = with(binding) {
        imageViewBack.setOnClickListener {
            navigator.goBack()
        }

        buttonSubscribeNow.setOnClickListener {
            if (subscriptionTypeAdapter.items?.any { it.isSelected } == false) {
                showErrorMessage(getString(R.string.validation_please_select_subscription_type))
            } else {
                if (getIsFromSignUp == true) {
                    val successBottomSheet = SuccessBottomSheet()
                    val bundle = Bundle()
                    bundle.putBoolean("isSignUp", true)
                    successBottomSheet.arguments = bundle
                    successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
                } else {
                    navigator.goBack()
                }
            }
        }

        textViewSkip.setOnClickListener {
            val successBottomSheet = SuccessBottomSheet()
            val bundle = Bundle()
            bundle.putBoolean("isSignUp", true)
            successBottomSheet.arguments = bundle
            successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
        }
    }

    private fun setUpRecyclerView() = with(binding) {
        recyclerViewSubscriptionType.apply {
            adapter = subscriptionTypeAdapter
            layoutManager = GridLayoutManager(requireContext(), 2, RecyclerView.VERTICAL, false)
        }

        recyclerView.apply {
            adapter = subscriptionFeatureAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun setUpData() {
        if (getIsFromSignUp == true) binding.textViewSkip.show() else binding.textViewSkip.hide()
        subscriptionTypeResponseList.clear()
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Basic",
                subscriptionAmount = "$5K",
                subscriptionPercentage = "(0.4%)"
            )
        )
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Silver",
                subscriptionAmount = "$10K",
                subscriptionPercentage = "(0.5%)"
            )
        )
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Bronze",
                subscriptionAmount = "$25K",
                subscriptionPercentage = "(0.6%)"
            )
        )
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Gold",
                subscriptionAmount = "$50K",
                subscriptionPercentage = "(0.7%)"
            )
        )
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Diamond",
                subscriptionAmount = "$100K",
                subscriptionPercentage = "(0.75%)"
            )
        )
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Platinum",
                subscriptionAmount = "$250K",
                subscriptionPercentage = "(0.8%)"
            )
        )
        subscriptionTypeResponseList.add(
            SubscriptionTypeResponse(
                subscriptionType = "Platinum+",
                subscriptionAmount = "$500K",
                subscriptionPercentage = "(1%)"
            )
        )
        howItWorksResponseList.clear()
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Lorem Ipsum is simply",
                message = "Lorem Ipsum is simply dummy text of the printing and typesetting industry"
            )
        )
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Lorem Ipsum is simply",
                message = "Lorem Ipsum is simply dummy text of the printing and typesetting industry"
            )
        )
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Lorem Ipsum is simply",
                message = "Lorem Ipsum is simply dummy text of the printing and typesetting industry"
            )
        )
        subscriptionTypeAdapter.setItems(subscriptionTypeResponseList, 1)
        subscriptionFeatureAdapter.setItems(howItWorksResponseList, 1)
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }
}