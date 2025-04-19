package com.walkearn.ui.auth.adapter

import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.walkearn.data.pojo.request.TutorialContent
import com.walkearn.ui.auth.fragment.AuthTutorialContentFragment

class TutorialViewPagerAdapter(
    fragment: Fragment, private val tutorialFragmentList: ArrayList<TutorialContent>
) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int {
        return tutorialFragmentList.size
    }

    override fun createFragment(position: Int): Fragment {
        val tutorialContentFragment = AuthTutorialContentFragment()
        tutorialContentFragment.arguments = bundleOf(
            "tutorialContent" to tutorialFragmentList[position]
        )
        return tutorialContentFragment
    }

}