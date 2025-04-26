package com.walkearn.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import com.walkearn.R
import com.walkearn.data.response.ProfileGeneralData
import com.walkearn.databinding.ProfileFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.ProfileGeneralAdapter
import com.walkearn.ui.home.adapter.ProfileSettingsAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : BaseFragment<ProfileFragmentBinding>() {

    private val profileGeneralAdapter by lazy {
        ProfileGeneralAdapter()
    }

    private val profileSettingsAdapter by lazy {
        ProfileSettingsAdapter()
    }

    private val profileLogoutAndDeleteAdapter by lazy {
        ProfileSettingsAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
        attachToRoot: Boolean
    ): ProfileFragmentBinding {
        return ProfileFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setAdapter()
        setClickListener()
    }

    private fun setAdapter() = with(binding) {
        recyclerViewGeneral.apply {
            adapter = profileGeneralAdapter
            profileGeneralAdapter.setItems(
                arrayListOf(
                    ProfileGeneralData(
                        icon = R.drawable.ic_crown,
                        title = "Bronze Level",
                        message = "Upgrade to earn more per step!"
                    ),
                    ProfileGeneralData(
                        icon = R.drawable.ic_pending,
                        title = "KYC Pending",
                        message = "Required for secure withdrawals."
                    ),
                    ProfileGeneralData(
                        icon = R.drawable.image_refer_earn,
                        title = "Refer & Earn",
                        message = "Invite friends to join and earn rewards when they subscribe!"
                    ),
                ), 1
            )
        }

        recyclerViewSettings.apply {
            adapter = profileSettingsAdapter
            profileSettingsAdapter.setItems(
                arrayListOf(
                    ProfileGeneralData(title = "Change Password"),
                    ProfileGeneralData(title = "Rate App"),
                    ProfileGeneralData(title = "Share App"),
                    ProfileGeneralData(title = "Terms & Conditions"),
                    ProfileGeneralData(title = "Privacy Policy"),
                    ProfileGeneralData(title = "FAQs"),
                    ProfileGeneralData(title = "About Us"),
                    ProfileGeneralData(title = "Contact us"),
                ), 1
            )
        }

        recyclerViewLogOutAndDelete.apply {
            adapter = profileLogoutAndDeleteAdapter
            profileLogoutAndDeleteAdapter.setItems(
                arrayListOf(
                    ProfileGeneralData(title = "Delete Account"),
                    ProfileGeneralData(title = "Logout"),
                ), 1
            )
        }
    }

    private fun setClickListener() = with(binding) {
        layoutBankDetails.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, BankDetailsFragment::class.java)
                .start()
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_profile))
            .setToolbarTitleColor(R.color.white)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}