package com.example.penjualanfurnitureperumahan.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.FragmentCartBinding
import com.example.penjualanfurnitureperumahan.ui.activity.CheckoutActivity
import com.example.penjualanfurnitureperumahan.ui.adapter.CartAdapter
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter
import com.example.penjualanfurnitureperumahan.viewmodel.CartViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class CartFragment : Fragment() {

    private var _binding: FragmentCartBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CartViewModel by viewModels {
        ViewModelFactory(requireContext())
    }

    private lateinit var adapter: CartAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnCheckout.setOnClickListener {
            val items = viewModel.cartItems.value ?: emptyList()
            if (items.isEmpty()) {
                Toast.makeText(requireContext(), "Keranjang masih kosong", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(requireContext(), CheckoutActivity::class.java))
            }
        }

        binding.btnClearCart.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Kosongkan Keranjang")
                .setMessage("Apakah Anda yakin ingin menghapus semua produk dari keranjang?")
                .setIcon(R.drawable.ic_delete)
                .setPositiveButton("Kosongkan") { _, _ ->
                    viewModel.clearCart()
                    Toast.makeText(requireContext(), "Keranjang berhasil dikosongkan", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        binding.btnStartShopping.setOnClickListener {
            activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
                ?.selectedItemId = R.id.navigation_home
        }
    }

    private fun setupRecyclerView() {
        adapter = CartAdapter(
            onIncreaseClick = { item -> viewModel.increaseQuantity(item.itemKey) },
            onDecreaseClick = { item -> viewModel.decreaseQuantity(item.itemKey) },
            onDeleteClick = { item ->
                viewModel.removeItem(item.itemKey)
                Toast.makeText(requireContext(), "${item.furniture.name} dihapus dari keranjang", Toast.LENGTH_SHORT).show()
            }
        )

        binding.rvCartItems.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@CartFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewModel.cartItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            val isEmpty = items.isNullOrEmpty()
            binding.layoutEmptyCart.visibility = if (isEmpty) View.VISIBLE else View.GONE
            binding.cardCartBottom.visibility = if (isEmpty) View.GONE else View.VISIBLE
            binding.btnClearCart.visibility = if (isEmpty) View.GONE else View.VISIBLE
            val totalQty = items?.sumOf { it.quantity } ?: 0
            binding.tvCartSubtitle.text = "$totalQty unit furnitur dipilih"
        }

        viewModel.subtotal.observe(viewLifecycleOwner) { total ->
            binding.tvCartSubtotal.text = CurrencyFormatter.formatRupiah(total)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
