package com.example.penjualanfurnitureperumahan

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.penjualanfurnitureperumahan.databinding.ActivityMainBinding
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.ui.activity.LoginActivity
import com.example.penjualanfurnitureperumahan.ui.fragment.CartFragment
import com.example.penjualanfurnitureperumahan.ui.fragment.HomeFragment
import com.example.penjualanfurnitureperumahan.ui.fragment.OrdersFragment
import com.example.penjualanfurnitureperumahan.ui.fragment.ProfileFragment
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var activeTag: String = TAG_HOME

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        activeTag = savedInstanceState?.getString(KEY_ACTIVE_TAG) ?: TAG_HOME
        setupBottomNavigation(savedInstanceState)
        observeCartBadge()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_ACTIVE_TAG, activeTag)
    }

    private fun setupBottomNavigation(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, HomeFragment(), TAG_HOME)
                .commit()
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val tag = when (item.itemId) {
                R.id.navigation_home -> TAG_HOME
                R.id.navigation_cart -> TAG_CART
                R.id.navigation_orders -> TAG_ORDERS
                R.id.navigation_profile -> TAG_PROFILE
                else -> TAG_HOME
            }
            switchToFragment(tag)
            true
        }
    }

    private fun switchToFragment(targetTag: String) {
        if (targetTag == activeTag && supportFragmentManager.findFragmentByTag(targetTag)?.isVisible == true) {
            return
        }
        val tx = supportFragmentManager.beginTransaction()
        supportFragmentManager.fragments.forEach { frag ->
            if (frag.isAdded && !frag.isHidden) {
                tx.hide(frag)
            }
        }
        val existing = supportFragmentManager.findFragmentByTag(targetTag)
        if (existing != null) {
            tx.show(existing)
        } else {
            val newFrag: Fragment = when (targetTag) {
                TAG_CART -> CartFragment()
                TAG_ORDERS -> OrdersFragment()
                TAG_PROFILE -> ProfileFragment()
                else -> HomeFragment()
            }
            tx.add(R.id.fragmentContainer, newFrag, targetTag)
        }
        tx.commit()
        activeTag = targetTag
    }

    private fun observeCartBadge() {
        lifecycleScope.launch {
            CartRepository.getInstance(this@MainActivity).cartItems.collect { items ->
                val badge = binding.bottomNavigation.getOrCreateBadge(R.id.navigation_cart)
                if (items.isNotEmpty()) {
                    badge.isVisible = true
                    badge.number = items.sumOf { it.quantity }
                } else {
                    badge.isVisible = false
                }
            }
        }
    }

    companion object {
        private const val KEY_ACTIVE_TAG = "active_tab_tag"
        private const val TAG_HOME = "home"
        private const val TAG_CART = "cart"
        private const val TAG_ORDERS = "orders"
        private const val TAG_PROFILE = "profile"
    }
}
