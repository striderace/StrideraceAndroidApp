package com.walkearn.ui.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context.CLIPBOARD_SERVICE
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import com.walkearn.BuildConfig
import com.walkearn.R
import com.walkearn.data.response.HowItWorksResponse
import com.walkearn.databinding.ReferAndEarnFragmentBinding
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.adapter.HowIWorksAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReferAndEarnFragment : BaseFragment<ReferAndEarnFragmentBinding>() {

    private val howIWorksAdapter by lazy {
        HowIWorksAdapter()
    }

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): ReferAndEarnFragmentBinding {
        return ReferAndEarnFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        binding.textViewReferralCode.text = session.user?.referralCode
        setAdapter()
        setClickListener()
    }

    private fun setAdapter() = with(binding) {
        recyclerView.apply {
            adapter = howIWorksAdapter
            howIWorksAdapter.setItems(
                arrayListOf(
                    HowItWorksResponse(
                        title = "1. Invite & Earn",
                        message = "Share your promocode with friends. When they sign up and purchase a subscription, you both earn bonus Taka."
                    ),
                    HowItWorksResponse(
                        title = "2. Reward Release Time",
                        message = "Referral rewards will be credited within 24-48 hours after the referred user's subscription is active."
                    ),
                    HowItWorksResponse(
                        title = "3. Referral Commission Structure",
                        message = "1. User 1 refers User 2:\n- User 1 receives 7% of subscription\n\n2. User 2 refers User 3:\n- User 1 receives 4% of subscription\n- User 2 receives 7% of subscription\n\n3. User 3 refers User 4:\n- User 1 receives 3% of subscription\n- User 2 receives 4% of subscription\n- User 3 receives 7% of subscription"
                    ),
                ), 1
            )
        }
    }

    private fun setClickListener() = with(binding) {
        buttonInViteNow.setOnClickListener {
            inviteUser()
        }

        textViewReferralCode.setOnClickListener {
            copyCode()
        }
    }

    private fun inviteUser() {
        val message = StringBuilder().apply {
            append("Hello, 👋\n\n")
            append("Please refer my code to earn more 🎉\n\n")
            append("Referral Code: ${session.user?.referralCode}\n\n")
            append("Download the ${getString(R.string.app_name)} now.\n\n")
            append("Play Store: https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}\n") // Replace with your actual package name
        }.toString()
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, message)
            type = "text/*"
        }
        startActivity(Intent.createChooser(sendIntent, "Invite Now"))
    }

    private fun copyCode() = with(binding) {
        val textToCopy = textViewReferralCode.text.toString()
        val clipboard = requireContext().getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Copied Text", textToCopy)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(requireContext(), "Text copied to clipboard!", Toast.LENGTH_SHORT).show()
    }

    override fun setUpToolbar() = with(binding.customToolbar) {
        toolbar.showToolbar(false)

        setToolbarColor(android.R.color.transparent).showBackButton(true)
            .setBackButtonIcon(R.drawable.ic_back).build()

        setOnBackButtonClickListener {
            navigator.goBack()
        }
    }
}