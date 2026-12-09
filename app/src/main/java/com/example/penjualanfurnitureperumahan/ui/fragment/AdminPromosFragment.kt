package com.example.penjualanfurnitureperumahan.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.DialogAdminPromoFormBinding
import com.example.penjualanfurnitureperumahan.databinding.FragmentAdminPromosBinding
import com.example.penjualanfurnitureperumahan.model.AdminPromoRequest
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.ui.adapter.AdminPromoAdapter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.AdminViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AdminPromosFragment : Fragment() {

    private var _binding: FragmentAdminPromosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by activityViewModels { ViewModelFactory(requireContext()) }
    private lateinit var adapter: AdminPromoAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminPromosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AdminPromoAdapter(
            onToggleActive = { promo -> viewModel.togglePromo(promo) },
            onEditClick = { promo -> showPromoFormDialog(promo) },
            onDeleteClick = { promo ->
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Hapus Promo?")
                    .setMessage("Kode promo '${promo.code}' akan dihapus.")
                    .setPositiveButton("Hapus") { _, _ -> viewModel.deletePromo(promo) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        )

        binding.rvAdminPromos.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AdminPromosFragment.adapter
        }

        binding.fabAddPromo.setOnClickListener { showPromoFormDialog(null) }
        binding.swipeRefreshAdminPromos.setOnRefreshListener { viewModel.loadPromos() }

        viewModel.promosState.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshAdminPromos.isRefreshing = false
            if (resource is Resource.Success) {
                adapter.submitList(resource.data ?: emptyList())
            }
        }
    }

    private fun showPromoFormDialog(existing: Promo?) {
        val form = DialogAdminPromoFormBinding.inflate(layoutInflater)
        if (existing != null) {
            form.tvFormPromoTitle.text = "Edit Promo ${existing.code}"
            form.etFormPromoCode.setText(existing.code)
            form.etFormPromoName.setText(existing.title)
            form.etFormPromoValue.setText(existing.discountValue.toString())
            form.etFormPromoMax.setText(existing.maxDiscount.toString())
            form.etFormPromoMin.setText(existing.minPurchase.toString())
            if (existing.discountType == "fixed") {
                form.chipPromoFixed.isChecked = true
            } else {
                form.chipPromoPercent.isChecked = true
            }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setView(form.root)
            .setPositiveButton("Simpan") { _, _ ->
                val code = form.etFormPromoCode.text?.toString()?.trim()?.uppercase() ?: ""
                val title = form.etFormPromoName.text?.toString()?.trim() ?: ""
                val value = form.etFormPromoValue.text?.toString()?.toLongOrNull() ?: 0L
                val maxDisc = form.etFormPromoMax.text?.toString()?.toLongOrNull() ?: 0L
                val minPurch = form.etFormPromoMin.text?.toString()?.toLongOrNull() ?: 0L
                val type = if (form.chipGroupPromoType.checkedChipId == R.id.chipPromoFixed) "fixed" else "percent"

                if (code.isBlank() || title.isBlank() || value <= 0L) {
                    Toast.makeText(requireContext(), "Lengkapi kode, judul, dan nilai diskon", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                viewModel.savePromo(
                    AdminPromoRequest(
                        action = "save",
                        id = existing?.id ?: 0,
                        code = code,
                        title = title,
                        discountType = type,
                        discountValue = value,
                        maxDiscount = maxDisc,
                        minPurchase = minPurch,
                        isActive = existing?.isActive ?: 1
                    )
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
