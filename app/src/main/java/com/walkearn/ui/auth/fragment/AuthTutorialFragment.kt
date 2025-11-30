package com.walkearn.ui.auth.fragment

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.walkearn.R
import com.walkearn.data.URLFactory
import com.walkearn.data.pojo.request.TutorialContent
import com.walkearn.databinding.AuthTutorialFragmentBinding
import com.walkearn.ui.activity.IsolatedActivity
import com.walkearn.ui.auth.adapter.TabIndicatorTutorialAdapter
import com.walkearn.ui.auth.adapter.TutorialViewPagerAdapter
import com.walkearn.ui.base.BaseFragment
import com.walkearn.ui.home.WebViewFragment
import com.walkearn.utils.extension.changeStatusBarColor
import com.walkearn.utils.extension.trimmedText
import com.walkearn.utils.textdecorator.TextDecorator
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthTutorialFragment : BaseFragment<AuthTutorialFragmentBinding>() {

    private lateinit var tabIndicatorAdapter: TabIndicatorTutorialAdapter
    private val tutorialContentList = ArrayList<TutorialContent>()

    override fun createViewBinding(
        inflater: LayoutInflater, container: ViewGroup?, attachToRoot: Boolean
    ): AuthTutorialFragmentBinding {
        return AuthTutorialFragmentBinding.inflate(layoutInflater)
    }

    override fun bindData() {
        setUpTextDecorator()
        setViewPager()
        setUpRecyclerView()
        setUpClickListener()
    }

    private fun setUpClickListener() = with(binding) {
        buttonCreateAccount.setOnClickListener {
            navigator.load(SignUpFragment::class.java).replace(true)
        }
    }

    private fun setUpTextDecorator() = with(binding) {
        TextDecorator.decorate(
            textViewAlreadyHaveAccountLogin, textViewAlreadyHaveAccountLogin.trimmedText
        ).setTextColor(R.color.colorAccent, getString(R.string.label_log_in)).setTypeface(
            ResourcesCompat.getFont(requireContext(), R.font.golos_bold),
            getString(R.string.label_log_in)
        ).makeTextClickable(
            false, getString(R.string.label_log_in)
        ) { _, _ ->
            navigator.load(LoginFragment::class.java).replace(true)
        }.setBackgroundColor(
            android.R.color.black, getString(R.string.label_log_in)
        ).build()

        TextDecorator.decorate(
            textViewTermsConditions, textViewTermsConditions.trimmedText
        ).setTextColor(
            R.color.colorAccent,
            getString(R.string.label_terms_service),
            getString(R.string.label_privacy_policy)
        ).setTypeface(
            ResourcesCompat.getFont(requireContext(), R.font.golos_medium),
            getString(R.string.label_terms_service),
            getString(R.string.label_privacy_policy)
        ).makeTextClickable(
            false, getString(R.string.label_terms_service), getString(R.string.label_privacy_policy)
        ) { _, text ->
            if (text == getString(R.string.label_terms_service)) {
                navigator.loadActivity(
                    IsolatedActivity::class.java, WebViewFragment::class.java
                ).addBundle(
                    WebViewFragment.createBundle(
                        title = "Terms of Services", url = URLFactory.CMS.TERMS_CONDITION
                    )
                ).start()
            } else {
                navigator.loadActivity(
                    IsolatedActivity::class.java, WebViewFragment::class.java
                ).addBundle(
                    WebViewFragment.createBundle(
                        title = "Privacy Policy", url = URLFactory.CMS.PRIVACY_POLICY
                    )
                ).start()
            }
        }.setBackgroundColor(
            R.color.black,
            getString(R.string.label_terms_service),
            getString(R.string.label_privacy_policy)
        ).build()
    }

    private fun setViewPager() = with(binding) {
        tabIndicatorAdapter = TabIndicatorTutorialAdapter(tutorialContentList)
        recyclerViewLineIndicator.adapter = tabIndicatorAdapter
        tutorialContentList.clear()
        tutorialContentList.add(
            TutorialContent(
                image = R.drawable.image_app_logo,
                tutorialTextTitle = "Track Your Steps, Earn\nRewards",
                tutorialTextDetails = "Start walking and watch your steps turn\ninto silver coins every day."
            )
        )
        tutorialContentList.add(
            TutorialContent(
                image = R.drawable.image_app_logo,
                tutorialTextTitle = "Track Your History &\nCash Out",
                tutorialTextDetails = "Start walking and watch your steps turn\ninto silver coins every day."
            )
        )
        tutorialContentList.add(
            TutorialContent(
                image = R.drawable.image_app_logo,
                tutorialTextTitle = "Walk More, Earn\nMore",
                tutorialTextDetails = "Start walking and watch your steps turn\ninto silver coins every day."
            )
        )
        val adapter = TutorialViewPagerAdapter(this@AuthTutorialFragment, tutorialContentList)
        viewPagerTutorial.adapter = adapter
        viewPagerTutorial.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                tabIndicatorAdapter.updateSelectedPosition(position)
            }
        })
    }

    private fun setUpRecyclerView() = with(binding) {
        recyclerViewLineIndicator.apply {
            adapter = tabIndicatorAdapter
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
        }
    }

    override fun setUpToolbar() = with(toolbar) {
        showToolbar(false).build()
    }

    override fun onResume() {
        super.onResume()
        requireActivity().changeStatusBarColor(
            ContextCompat.getColor(requireContext(), R.color.black), false
        )
    }
}