package com.example.eatik.ui

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class MenuPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> MenuListFragment.newInstance("Makanan")
            1 -> MenuListFragment.newInstance("Minuman")
            else -> MenuListFragment()
        }
    }
}
