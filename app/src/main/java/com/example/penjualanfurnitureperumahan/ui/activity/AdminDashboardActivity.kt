package com.example.penjualanfurnitureperumahan.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.penjualanfurnitureperumahan.MainActivity
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ActivityAdminDashboardBinding
import com.example.penjualanfurnitureperumahan.ui.fragment.AdminCatalogFragment
import com.example.penjualanfurnitureperumahan.ui.fragment.AdminOrdersFragment
import com.example.penjualanfurnitureperumahan.ui.fragment.AdminOverviewFragment
import com.example.penjualanfurnitureperumahan.ui.fragment.AdminPromosFragment
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.viewmodel.AdminViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private val viewModel: AdminViewModel by viewModels { ViewModelFactory(this) }
    private var activeTag: String = TAG_OVERVIEW

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)
        if (!session.isLoggedIn()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.adminMain) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, 0)
            insets
        }

        val user = session.getUser()
        binding.tvAdminSubtitle.text = "${user?.name ?: "Admin"} • Console Manajemen"

        setupHeaderButtons(session)
        activeTag = savedInstanceState?.getString(KEY_ADMIN_TAG) ?: TAG_OVERVIEW
        setupNavigation(savedInstanceState)
        observeActionResults()
        viewModel.loadAll()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_ADMIN_TAG, activeTag)
    }

    private fun setupHeaderButtons(session: SessionManager) {
        binding.btnAdminStorefront.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        binding.btnAdminSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        binding.btnAdminLogout.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Keluar dari Admin?")
                .setMessage("Anda akan kembali ke halaman login.")
                .setPositiveButton("Keluar") { _, _ ->
                    session.logout()
                    val intent = Intent(this, LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun setupNavigation(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.adminFragmentContainer, AdminOverviewFragment(), TAG_OVERVIEW)
                .commit()
        }

        binding.adminBottomNavigation.setOnItemSelectedListener { item ->
            val tag = when (item.itemId) {
                R.id.admin_nav_orders -> TAG_ORDERS
                R.id.admin_nav_catalog -> TAG_CATALOG
                R.id.admin_nav_promos -> TAG_PROMOS
                else -> TAG_OVERVIEW
            }
            switchTab(tag)
            true
        }
    }

    private fun switchTab(targetTag: String) {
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
            val frag: Fragment = when (targetTag) {
                TAG_ORDERS -> AdminOrdersFragment()
                TAG_CATALOG -> AdminCatalogFragment()
                TAG_PROMOS -> AdminPromosFragment()
                else -> AdminOverviewFragment()
            }
            tx.add(R.id.adminFragmentContainer, frag, targetTag)
        }
        tx.commit()
        activeTag = targetTag
    }

    private fun observeActionResults() {
        viewModel.actionResult.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(this, resource.data ?: "Berhasil", Toast.LENGTH_SHORT).show()
                    viewModel.resetActionResult()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal memproses", Toast.LENGTH_LONG).show()
                    viewModel.resetActionResult()
                }
                else -> {}
            }
        }
    }

    companion object {
        private const val KEY_ADMIN_TAG = "admin_active_tag"
        private const val TAG_OVERVIEW = "admin_overview"
        private const val TAG_ORDERS = "admin_orders"
        private const val TAG_CATALOG = "admin_catalog"
        private const val TAG_PROMOS = "admin_promos"
    }
}
