package com.walkearn.ui.auth.fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.SignUpRequest
import com.walkearn.data.pojo.response.GetSubscriptionListResponse
import com.walkearn.data.response.HowItWorksResponse
import com.walkearn.databinding.AuthSubscriptionFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.adapter.SubscriptionFeatureAdapter
import com.walkearn.ui.auth.adapter.SubscriptionTypeAdapter
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.utils.extension.hide
import com.walkearn.utils.extension.show
import com.walkearn.utils.extension.trimmedText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SubscriptionFragment : BaseFragment<AuthSubscriptionFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    companion object {
        const val IS_FROM_SIGNUP = "isFromSignUp"

        fun createBundle(isFromSignUp: Boolean) = bundleOf(IS_FROM_SIGNUP to isFromSignUp)
    }

    private var subscriptionTypeResponse = GetSubscriptionListResponse()
    private val howItWorksResponseList = ArrayList<HowItWorksResponse>()

    private val subscriptionSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("subscriptionSuccess")?.let {
                    activity?.apply {
                        val intent = Intent()
                        intent.putExtra("subscriptionSuccess", it)
                        setResult(Activity.RESULT_OK, intent)
                        finish()
                    }
                }
            }
        }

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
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
            val priceText = editTextPrice.trimmedText
            when {
                priceText.isEmpty() -> {
                    showErrorMessage("Please enter subscription amount")
                }

                priceText.toInt() !in 5000..500000 -> {
                    showErrorMessage("Please enter subscription amount in between 5000 to 500000")
                }

                else -> {
                    callAddSubscriptionAmount(priceText)
                }
            }
        }

        textViewSkip.setOnClickListener {
            val successBottomSheet = SuccessBottomSheet {}
            val bundle = Bundle()
            bundle.putBoolean("isSignUp", true)
            successBottomSheet.arguments = bundle
            successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
        }

        subscriptionTypeAdapter.setOnItemClickListener {
            subscriptionTypeResponse = it
        }
    }

    private fun setUpRecyclerView() = with(binding) {
        recyclerViewSubscriptionType.apply {
            adapter = subscriptionTypeAdapter
            layoutManager = GridLayoutManager(requireContext(), 1, RecyclerView.VERTICAL, false)
        }

        recyclerView.apply {
            adapter = subscriptionFeatureAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false)
        }
    }

    private fun setUpData() {
        if (getIsFromSignUp == true) binding.textViewSkip.show() else binding.textViewSkip.hide()
        howItWorksResponseList.clear()
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Subscription Validity",
                message = "Each subscription is valid for 1 year (365 days) from the date of purchase."
            )
        )
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Multiple Subscription",
                message = "Users can purchase multiple subscriptions."
            )
        )
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Start Earning After Subscription",
                message = "You can only start earning Taka by walking after an active subscription is purchased."
            )
        )
        howItWorksResponseList.add(
            HowItWorksResponse(
                title = "Subscription Activation",
                message = "Your subscription will be activated once the admin approves it after successful payment."
            )
        )
        subscriptionFeatureAdapter.setItems(howItWorksResponseList, 1)
    }

    private fun callAddSubscriptionAmount(price: String) {
        showLoader()
        loginViewModel.getSubByAmount(
            SignUpRequest(
                amount = price
            )
        )
    }

    private fun observeLiveData() {
        loginViewModel.getSubByAmountLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let { res ->
                        hideLoader()
                        if (getIsFromSignUp == true) {
                            val successBottomSheet = SuccessBottomSheet {}
                            val bundle = Bundle()
                            bundle.putBoolean("isSignUp", true)
                            successBottomSheet.arguments = bundle
                            successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
                        } else {
                            navigator.loadActivity(
                                IsolatedActivity::class.java,
                                AuthAddSubscriptionFragment::class.java
                            ).forResult(subscriptionSuccessResult).addBundle(
                                AuthAddSubscriptionFragment.createBundle(
                                    subscriptionListResponse = subscriptionTypeResponse,
                                    subAmount = binding.editTextPrice.trimmedText,
                                    subId = res.id.toString(),
                                    subName = res.name.toString(),
                                    subPer = res.percentage.toString()
                                )
                            ).start()
                        }
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }
}