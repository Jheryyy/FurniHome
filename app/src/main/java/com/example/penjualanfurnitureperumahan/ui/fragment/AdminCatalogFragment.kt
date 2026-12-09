package com.example.penjualanfurnitureperumahan.ui.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.DialogAdminFurnitureFormBinding
import com.example.penjualanfurnitureperumahan.databinding.FragmentAdminCatalogBinding
import com.example.penjualanfurnitureperumahan.model.AdminFurnitureRequest
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.ui.adapter.AdminFurnitureAdapter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.AdminViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AdminCatalogFragment : Fragment() {

    private var _binding: FragmentAdminCatalogBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by activityViewModels { ViewModelFactory(requireContext()) }
    private lateinit var adapter: AdminFurnitureAdapter

    private var allItems: List<Furniture> = emptyList()
    private var searchQuery: String = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminCatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = AdminFurnitureAdapter(
            onStockChange = { furn, newStock -> viewModel.updateStock(furn.id, newStock) },
            onEditClick = { furn -> showFurnitureFormDialog(furn) },
            onDeleteClick = { furn -> confirmDeleteFurniture(furn) }
        )

        binding.rvAdminCatalog.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AdminCatalogFragment.adapter
        }

        binding.etAdminSearchCatalog.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                applySearch()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.fabAddFurniture.setOnClickListener { showFurnitureFormDialog(null) }
        binding.swipeRefreshAdminCatalog.setOnRefreshListener { viewModel.loadCatalog() }

        viewModel.catalogState.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshAdminCatalog.isRefreshing = false
            if (resource is Resource.Success) {
                allItems = resource.data ?: emptyList()
                applySearch()
            }
        }
    }

    private fun applySearch() {
        val filtered = if (searchQuery.isBlank()) {
            allItems
        } else {
            allItems.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                    it.category.contains(searchQuery, ignoreCase = true) ||
                    it.houseType.contains(searchQuery, ignoreCase = true)
            }
        }
        adapter.submitList(filtered)
    }

    private fun confirmDeleteFurniture(furniture: Furniture) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Produk?")
            .setMessage("Produk '${furniture.name}' akan dihapus permanen dari katalog.")
            .setPositiveButton("Hapus") { _, _ -> viewModel.deleteFurniture(furniture.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showFurnitureFormDialog(existing: Furniture?) {
        val formBinding = DialogAdminFurnitureFormBinding.inflate(layoutInflater)
        if (existing != null) {
            formBinding.tvFormFurnTitle.text = "Edit Produk #${existing.id}"
            formBinding.etFormFurnName.setText(existing.name)
            formBinding.etFormFurnPrice.setText(existing.price.toString())
            formBinding.etFormFurnStock.setText(existing.stock.toString())
            formBinding.etFormFurnDimensions.setText(existing.dimensions)
            formBinding.etFormFurnMaterial.setText(existing.material)
            formBinding.etFormFurnVariants.setText(existing.variants.joinToString(", "))
            formBinding.etFormFurnImage.setText(existing.imageUrl)
            formBinding.etFormFurnDesc.setText(existing.description)
            formBinding.swFormFurnBundle.isChecked = existing.isBundle

            when (existing.category) {
                "Meja" -> formBinding.chipFormMeja.isChecked = true
                "Lemari" -> formBinding.chipFormLemari.isChecked = true
                "Kasur" -> formBinding.chipFormKasur.isChecked = true
                "Paket Rumah" -> formBinding.chipFormPaket.isChecked = true
                else -> formBinding.chipFormSofa.isChecked = true
            }
            when (existing.houseType) {
                "Tipe 36" -> formBinding.chipFormHouse36.isChecked = true
                "Tipe 45" -> formBinding.chipFormHouse45.isChecked = true
                "Tipe 60" -> formBinding.chipFormHouse60.isChecked = true
                else -> formBinding.chipFormHouseAll.isChecked = true
            }
        } else {
            formBinding.tvFormFurnTitle.text = "Tambah Produk Baru"
        }

        MaterialAlertDialogBuilder(requireContext())
            .setView(formBinding.root)
            .setPositiveButton("Simpan") { _, _ ->
                val name = formBinding.etFormFurnName.text?.toString()?.trim() ?: ""
                val price = formBinding.etFormFurnPrice.text?.toString()?.toLongOrNull() ?: 0L
                val stock = formBinding.etFormFurnStock.text?.toString()?.toIntOrNull() ?: 0
                if (name.isBlank() || price <= 0L) {
                    Toast.makeText(requireContext(), "Nama dan harga produk wajib valid", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val cat = when (formBinding.chipGroupFormCategory.checkedChipId) {
                    R.id.chipFormMeja -> "Meja"
                    R.id.chipFormLemari -> "Lemari"
                    R.id.chipFormKasur -> "Kasur"
                    R.id.chipFormPaket -> "Paket Rumah"
                    else -> "Sofa"
                }
                val house = when (formBinding.chipGroupFormHouse.checkedChipId) {
                    R.id.chipFormHouse36 -> "Tipe 36"
                    R.id.chipFormHouse45 -> "Tipe 45"
                    R.id.chipFormHouse60 -> "Tipe 60"
                    else -> "Semua Tipe"
                }
                val variants = (formBinding.etFormFurnVariants.text?.toString() ?: "")
                    .split(",").map { it.trim() }.filter { it.isNotBlank() }
                val img = formBinding.etFormFurnImage.text?.toString()?.trim() ?: ""

                viewModel.saveFurniture(
                    AdminFurnitureRequest(
                        action = "save",
                        id = existing?.id ?: 0,
                        name = name,
                        category = cat,
                        price = price,
                        dimensions = formBinding.etFormFurnDimensions.text?.toString()?.trim() ?: "-",
                        material = formBinding.etFormFurnMaterial.text?.toString()?.trim() ?: "-",
                        stock = stock,
                        description = formBinding.etFormFurnDesc.text?.toString()?.trim() ?: "",
                        imageUrl = img,
                        galleryUrls = if (img.isNotBlank()) listOf(img) else emptyList(),
                        variants = variants,
                        isBundle = formBinding.swFormFurnBundle.isChecked || cat == "Paket Rumah",
                        houseType = house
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
