package com.example.penjualanfurnitureperumahan.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.penjualanfurnitureperumahan.MainActivity
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.FragmentAdminOverviewBinding
import com.example.penjualanfurnitureperumahan.ui.activity.SettingsActivity
import com.example.penjualanfurnitureperumahan.ui.adapter.AdminFurnitureAdapter
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.AdminViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminOverviewFragment : Fragment() {

    private var _binding: FragmentAdminOverviewBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by activityViewModels { ViewModelFactory(requireContext()) }
    private lateinit var lowStockAdapter: AdminFurnitureAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lowStockAdapter = AdminFurnitureAdapter(
            onStockChange = { furn, newStock -> viewModel.updateStock(furn.id, newStock) },
            onEditClick = {
                activity?.findViewById<BottomNavigationView>(R.id.adminBottomNavigation)
                    ?.selectedItemId = R.id.admin_nav_catalog
            },
            onDeleteClick = { furn -> viewModel.deleteFurniture(furn.id) }
        )

        binding.rvAdminLowStock.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = lowStockAdapter
        }

        binding.cardKpiPending.setOnClickListener {
            activity?.findViewById<BottomNavigationView>(R.id.adminBottomNavigation)
                ?.selectedItemId = R.id.admin_nav_orders
        }

        binding.btnOverviewOpenStore.setOnClickListener {
            startActivity(Intent(requireContext(), MainActivity::class.java))
        }

        binding.btnOverviewSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        binding.swipeRefreshAdminOverview.setOnRefreshListener {
            viewModel.loadAll()
        }

        viewModel.dashboardState.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshAdminOverview.isRefreshing = false
            if (resource is Resource.Success) {
                val stats = resource.data ?: return@observe
                binding.tvAdminTotalRevenue.text = CurrencyFormatter.formatRupiah(stats.totalRevenue)
                binding.tvAdminRevenueSub.text =
                    "${stats.activeOrders} Aktif • ${stats.completedOrders} Selesai • ${stats.totalUsers} Penghuni"
                binding.tvKpiPending.text = stats.pendingOrders.toString()
                binding.tvKpiTotalOrders.text = stats.totalOrders.toString()
                binding.tvKpiLowStock.text = stats.lowStockCount.toString()
                binding.tvKpiCatalogPromo.text = "${stats.totalFurniture} • ${stats.activePromos} Promo"

                lowStockAdapter.submitList(stats.lowStockItems)
                binding.tvNoLowStock.visibility =
                    if (stats.lowStockItems.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
