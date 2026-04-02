package com.walkearn.ui.home

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.walkearn.BuildConfig
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.response.ProfileGeneralData
import com.walkearn.databinding.ProfileFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.fragment.SubscriptionFragment
import com.walkearn.ui.auth.viewmodel.LoginViewModel
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.bottomsheet.SuccessBottomSheet
import com.walkearn.ui.home.adapter.ProfileGeneralAdapter
import com.walkearn.ui.home.adapter.ProfileSettingsAdapter
import com.walkearn.utils.extension.currencyNumberFormatter
import com.walkearn.utils.extension.loadImageFromServerAnyProfile
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileFragment : BaseFragment<ProfileFragmentBinding>() {

    private val loginViewModel: LoginViewModel by viewModels()

    private val profileGeneralAdapter by lazy {
        ProfileGeneralAdapter()
    }

    private val profileSettingsAdapter by lazy {
        ProfileSettingsAdapter()
    }

    private val profileLogoutAndDeleteAdapter by lazy {
        ProfileSettingsAdapter()
    }

    private val contactSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("contactSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    private val changePasswordSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("changePasswordSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    private val editProfileSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("editProfileSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    private val bankAddUpdateSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("bankAddUpdateSuccess")?.let {
                    showMessage(it)
                    loginViewModel.getUserDetails()
                }
            }
        }

    private val bKashNagadAddUpdateSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("bKashNagadAddUpdateSuccess")?.let {
                    showMessage(it)
                    loginViewModel.getUserDetails()
                }
            }
        }

    private val subscriptionSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("subscriptionSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    private val kycSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("kycSuccess")?.let {
                    showMessage(it)
                    loginViewModel.getUserDetails()
                }
            }
        }

    private val withDrawSuccessResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                result.data?.extras?.getString("withDrawSuccess")?.let {
                    showMessage(it)
                }
            }
        }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): ProfileFragmentBinding {
        return ProfileFragmentBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        observeLiveData()
    }

    override fun bindData() {
        setUpData()
        setAdapter()
        setClickListener()
    }

    private fun setUpData() = with(binding) {
        textViewCoins.text = session.user?.earning.currencyNumberFormatter()
    }

    private fun setAdapter() = with(binding) {
        recyclerViewGeneral.apply {
            adapter = profileGeneralAdapter
            profileGeneralAdapter.setItems(
                arrayListOf(
                    ProfileGeneralData(
                        icon = R.drawable.ic_crown,
                        title = session.user?.subscriptionName.toString()
                            .ifEmpty { "Subscription Pending" },
                        message = "Upgrade to earn more per step!"
                    ),
                    ProfileGeneralData(
                        icon = if (session.user?.isKyc == "1") R.drawable.image_confirmed else R.drawable.ic_pending,
                        title = when (session.user?.isKyc) {
                            "1" -> {
                                "KYC"
                            }

                            "2" -> {
                                "KYC Requested"
                            }

                            else -> {
                                if (session.user?.isKyc == "0" && session.user?.kycFailed.isNullOrEmpty()
                                        .not()
                                ) {
                                    "KYC Failed"
                                } else {
                                    "KYC Pending"
                                }
                            }
                        },
                        message = "Required for secure withdrawals."
                    ),
                    ProfileGeneralData(
                        icon = R.drawable.image_refer_earn,
                        title = "Your Promocode",
                        message = "Invite friends to join and earn rewards when they subscribe with your promocode!"
                    ),
                ), 1
            )
        }

        recyclerViewSettings.apply {
            adapter = profileSettingsAdapter
            profileSettingsAdapter.setItems(
                arrayListOf(
                    ProfileGeneralData(title = "Steps History"),
                    ProfileGeneralData(title = "Change Password"),
                    ProfileGeneralData(title = "Rate App"),
                    ProfileGeneralData(title = "Share App"),
                    ProfileGeneralData(title = "Terms & Conditions"),
                    ProfileGeneralData(title = "Privacy Policy"),
                    ProfileGeneralData(title = "FAQs"),
                    ProfileGeneralData(title = "About Us"),
                    ProfileGeneralData(title = "Contact Us"),
                    ProfileGeneralData(title = "Live Chat on Telegram")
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
        textViewWithdraw.setOnClickListener {
            if (session.user?.isKyc == "1") {
                navigator.loadActivity(
                    IsolatedActivity::class.java, WithdrawCoinFragment::class.java
                ).forResult(withDrawSuccessResult).start()
            } else {
                val successBottomSheet = SuccessBottomSheet {}
                val bundle = Bundle()
                bundle.putBoolean("isFromProfileKyc", true)
                successBottomSheet.arguments = bundle
                successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
            }
        }

        textViewEditProfile.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, EditProfileFragment::class.java)
                .forResult(editProfileSuccessResult).start()
        }

        layoutBankDetails.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, BankDetailsFragment::class.java)
                .forResult(bankAddUpdateSuccessResult).start()
        }

        layoutBkashNagad.setOnClickListener {
            navigator.loadActivity(IsolatedActivity::class.java, BkashNagadFragment::class.java)
                .forResult(bKashNagadAddUpdateSuccessResult).start()
        }

        profileGeneralAdapter.setOnItemClickPositionListener { item, position ->
            when (position) {
                0 -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, SubscriptionFragment::class.java
                    ).forResult(subscriptionSuccessResult)
                        .addBundle(SubscriptionFragment.createBundle(isFromSignUp = false)).start()
                }

                1 -> {
                    when (session.user?.isKyc) {
                        "0" -> {
                            if (session.user?.kycFailed.toString().isEmpty()) {
                                navigator.loadActivity(
                                    IsolatedActivity::class.java, VerifyIdentityFragment::class.java
                                ).forResult(kycSuccessResult).start()
                            } else {
                                navigator.loadActivity(
                                    IsolatedActivity::class.java, VerifyIdentityFragment::class.java
                                ).addBundle(
                                    VerifyIdentityFragment.createBundle(
                                        kycFailed = session.user?.kycFailed.toString()
                                    )
                                ).forResult(kycSuccessResult).start()
                            }
                        }

                        "2" -> {
                            Toast.makeText(
                                requireContext(),
                                "KYC Requested. Please wait for admin approval.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        "3" -> {
                            Toast.makeText(
                                requireContext(),
                                session.user?.kycFailed.toString(),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                2 -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, ReferAndEarnFragment::class.java
                    ).start()
                }
            }
        }

        profileSettingsAdapter.setOnItemClickListener {
            when (it.title) {
                "Steps History" -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, UserStepsHistoryFragment::class.java
                    ).start()
                }

                "Change Password" -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, ChangePasswordFragment::class.java
                    ).forResult(changePasswordSuccessResult).start()
                }

                "Rate App" -> {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}")
                        )
                    )
                }

                "Share App" -> {
                    val shareIntent = Intent(Intent.ACTION_SEND)
                    shareIntent.type = "text/plain"
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
                    var shareMessage = "Let me recommend you this application\n\n"
                    shareMessage =
                        "${shareMessage}https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}".trimIndent()
                    shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
                    startActivity(Intent.createChooser(shareIntent, "Select one"))
                }

                "Contact Us" -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, ContactUsFragment::class.java
                    ).forResult(contactSuccessResult).start()
                }

                "Live Chat on Telegram" -> {
                    val username = "Striderace_support_center"
                    val telegramIntent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse("https://t.me/$username")
                        setPackage("org.telegram.messenger")
                    }

                    try {
                        startActivity(telegramIntent)
                    } catch (e: ActivityNotFoundException) {
                        val playStoreIntent = Intent(Intent.ACTION_VIEW).apply {
                            data =
                                Uri.parse("https://play.google.com/store/apps/details?id=org.telegram.messenger")
                        }
                        startActivity(playStoreIntent)
                    }
                }

                "Terms & Conditions" -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, WebViewFragment::class.java
                    ).addBundle(
                        WebViewFragment.createBundle(
                            title = "Terms & Conditions", url = URLFactory.CMS.TERMS_CONDITION
                        )
                    ).start()
                }

                "Privacy Policy" -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, WebViewFragment::class.java
                    ).addBundle(
                        WebViewFragment.createBundle(
                            title = "Privacy Policy", url = URLFactory.CMS.PRIVACY_POLICY
                        )
                    ).start()
                }

                "FAQs" -> {
                    navigator.loadActivity(IsolatedActivity::class.java, FAQFragment::class.java)
                        .start()
                }

                "About Us" -> {
                    navigator.loadActivity(
                        IsolatedActivity::class.java, WebViewFragment::class.java
                    ).addBundle(
                        WebViewFragment.createBundle(
                            title = "About Us", url = URLFactory.CMS.ABOUT_US
                        )
                    ).start()
                }
            }
        }

        profileLogoutAndDeleteAdapter.setOnItemClickListener {
            when (it.title) {
                "Delete Account" -> {
                    val successBottomSheet = SuccessBottomSheet {}
                    val bundle = Bundle()
                    bundle.putBoolean("isForDeleteAccount", true)
                    successBottomSheet.arguments = bundle
                    successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
                }

                "Logout" -> {
                    val successBottomSheet = SuccessBottomSheet {}
                    val bundle = Bundle()
                    bundle.putBoolean("isForLogout", true)
                    successBottomSheet.arguments = bundle
                    successBottomSheet.show(childFragmentManager, successBottomSheet.tag)
                }
            }
        }
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back)
            .setToolbarTitle(getString(R.string.title_profile)).setToolbarTitleColor(R.color.white)
            .build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.textViewUserName.text = session.user?.fullname
        binding.imageViewUserProfile.loadImageFromServerAnyProfile(session.user?.profileImage)
    }

    private fun observeLiveData() {
        loginViewModel.getUserDetailsLiveData.observe(this, onChange = { responseBody ->
            when (responseBody.responseCode) {
                URLFactory.StatusCode.CODE_SUCCESS -> {
                    responseBody.data?.let {
                        session.user = it
                        setAdapter()
                    }
                }

                else -> {
                    hideLoader()
                    showErrorMessage(responseBody.message)
                }
            }
        })
    }
}