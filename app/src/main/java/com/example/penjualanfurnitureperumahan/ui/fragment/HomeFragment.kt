package com.example.penjualanfurnitureperumahan.ui.fragment

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.DialogFilterCatalogBinding
import com.example.penjualanfurnitureperumahan.databinding.FragmentHomeBinding
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.ui.activity.AdminDashboardActivity
import com.example.penjualanfurnitureperumahan.ui.activity.DetailActivity
import com.example.penjualanfurnitureperumahan.ui.activity.WishlistActivity
import com.example.penjualanfurnitureperumahan.ui.adapter.FurnitureAdapter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.viewmodel.FurnitureViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.OrderViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FurnitureViewModel by viewModels { ViewModelFactory(requireContext()) }
    private val orderViewModel: OrderViewModel by viewModels { ViewModelFactory(requireContext()) }

    private lateinit var catalogAdapter: FurnitureAdapter
    private lateinit var bundleAdapter: FurnitureAdapter
    private var skeletonAnimator: ObjectAnimator? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupHeaderActions()
        setupRecyclerViews()
        setupSearch()
        setupCategoryChips()
        setupHouseTypeChips()
        observeViewModel()

        binding.swipeRefreshCatalog.setOnRefreshListener {
            viewModel.loadFurniture()
            orderViewModel.loadPromos()
        }

        orderViewModel.loadPromos()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadWishlist()
        viewModel.loadFurniture()
    }

    private fun setupHeaderActions() {
        val user = SessionManager(requireContext()).getUser()
        if (user?.role.equals("admin", ignoreCase = true)) {
            binding.btnHomeAdmin.visibility = View.VISIBLE
            binding.btnHomeAdmin.setOnClickListener {
                startActivity(Intent(requireContext(), AdminDashboardActivity::class.java))
            }
        }

        binding.btnHomeWishlist.setOnClickListener {
            startActivity(Intent(requireContext(), WishlistActivity::class.java))
        }

        binding.btnOpenFilter.setOnClickListener {
            showFilterBottomSheet()
        }

        binding.tvSeeAllBundles.setOnClickListener {
            binding.chipBundle.isChecked = true
        }

        binding.btnEmptyResetFilter.setOnClickListener {
            resetAllFilters()
        }
    }

    private fun setupRecyclerViews() {
        val openDetail: (Furniture) -> Unit = { furniture ->
            startActivity(
                Intent(requireContext(), DetailActivity::class.java).apply {
                    putExtra(DetailActivity.EXTRA_FURNITURE, furniture)
                }
            )
        }
        val quickAdd: (Furniture) -> Unit = { furniture ->
            CartRepository.getInstance(requireContext()).addToCart(furniture, 1)
            Snackbar.make(binding.root, "${furniture.name} masuk ke keranjang", Snackbar.LENGTH_SHORT)
                .setAction("Keranjang") {
                    activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)
                        ?.selectedItemId = R.id.navigation_cart
                }.show()
        }
        val toggleFav: (Furniture) -> Unit = { furniture ->
            viewModel.toggleWishlist(furniture) { saved ->
                val msg = if (saved) "Disimpan ke Favorit" else "Dihapus dari Favorit"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }

        catalogAdapter = FurnitureAdapter(
            onItemClick = openDetail,
            onQuickAddClick = quickAdd,
            onWishlistClick = toggleFav
        )

        bundleAdapter = FurnitureAdapter(
            onItemClick = openDetail,
            onQuickAddClick = quickAdd,
            onWishlistClick = toggleFav,
            isHorizontalCarousel = true
        )

        binding.rvFurnitureCatalog.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = catalogAdapter
        }

        binding.rvBundleFurniture.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = bundleAdapter
        }
    }

    private fun setupSearch() {
        binding.etSearchFurniture.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                binding.btnClearSearch.visibility = if (query.isNotEmpty()) View.VISIBLE else View.GONE
                viewModel.onSearchQueryChanged(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.btnClearSearch.setOnClickListener {
            binding.etSearchFurniture.setText("")
        }
    }

    private fun setupCategoryChips() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val category = if (checkedIds.isEmpty()) {
                "Semua"
            } else {
                when (checkedIds.first()) {
                    R.id.chipBundle -> "Paket Rumah"
                    R.id.chipSofa -> "Sofa"
                    R.id.chipMeja -> "Meja"
                    R.id.chipLemari -> "Lemari"
                    R.id.chipKasur -> "Kasur"
                    else -> "Semua"
                }
            }
            viewModel.setCategory(category)
        }
    }

    private fun setupHouseTypeChips() {
        binding.chipGroupHouseTypes.setOnCheckedStateChangeListener { _, checkedIds ->
            val house = if (checkedIds.isEmpty()) {
                "Semua Tipe"
            } else {
                when (checkedIds.first()) {
                    R.id.chipHomeHouse36 -> "Tipe 36"
                    R.id.chipHomeHouse45 -> "Tipe 45"
                    R.id.chipHomeHouse60 -> "Tipe 60"
                    else -> "Semua Tipe"
                }
            }
            viewModel.setHouseType(house)
            updateActiveFilterBadge()
        }
    }

    private fun showFilterBottomSheet() {
        val dialog = BottomSheetDialog(requireContext())
        val sheetBinding = DialogFilterCatalogBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        when (viewModel.selectedHouseType.value) {
            "Tipe 36" -> sheetBinding.chipHouse36.isChecked = true
            "Tipe 45" -> sheetBinding.chipHouse45.isChecked = true
            "Tipe 60" -> sheetBinding.chipHouse60.isChecked = true
            else -> sheetBinding.chipHouseAll.isChecked = true
        }

        val (curMin, curMax) = viewModel.priceRange.value ?: Pair(null, null)
        when {
            curMin == null && curMax == 3_000_000L -> sheetBinding.chipPriceLow.isChecked = true
            curMin == 3_000_000L && curMax == 6_000_000L -> sheetBinding.chipPriceMid.isChecked = true
            curMin == 6_000_000L && curMax == null -> sheetBinding.chipPriceHigh.isChecked = true
            else -> sheetBinding.chipPriceAll.isChecked = true
        }

        when (viewModel.selectedSort.value) {
            "price_asc" -> sheetBinding.chipSortPriceAsc.isChecked = true
            "price_desc" -> sheetBinding.chipSortPriceDesc.isChecked = true
            "rating" -> sheetBinding.chipSortRating.isChecked = true
            "newest" -> sheetBinding.chipSortNewest.isChecked = true
            else -> sheetBinding.chipSortDefault.isChecked = true
        }

        sheetBinding.btnResetFilter.setOnClickListener {
            resetAllFilters()
            dialog.dismiss()
        }

        sheetBinding.btnApplyFilter.setOnClickListener {
            val house = when (sheetBinding.chipGroupFilterHouse.checkedChipId) {
                R.id.chipHouse36 -> "Tipe 36"
                R.id.chipHouse45 -> "Tipe 45"
                R.id.chipHouse60 -> "Tipe 60"
                else -> "Semua Tipe"
            }
            val (minP, maxP) = when (sheetBinding.chipGroupFilterPrice.checkedChipId) {
                R.id.chipPriceLow -> Pair(null, 3_000_000L)
                R.id.chipPriceMid -> Pair(3_000_000L, 6_000_000L)
                R.id.chipPriceHigh -> Pair(6_000_000L, null)
                else -> Pair(null, null)
            }
            val sort = when (sheetBinding.chipGroupFilterSort.checkedChipId) {
                R.id.chipSortPriceAsc -> "price_asc"
                R.id.chipSortPriceDesc -> "price_desc"
                R.id.chipSortRating -> "rating"
                R.id.chipSortNewest -> "newest"
                else -> "default"
            }

            // Sync top quick house strip
            when (house) {
                "Tipe 36" -> binding.chipHomeHouse36.isChecked = true
                "Tipe 45" -> binding.chipHomeHouse45.isChecked = true
                "Tipe 60" -> binding.chipHomeHouse60.isChecked = true
                else -> binding.chipHomeHouseAll.isChecked = true
            }

            viewModel.applyFilters(house, sort, minP, maxP)
            updateActiveFilterBadge()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun resetAllFilters() {
        binding.etSearchFurniture.setText("")
        binding.chipAll.isChecked = true
        binding.chipHomeHouseAll.isChecked = true
        viewModel.applyFilters("Semua Tipe", "default", null, null)
        updateActiveFilterBadge()
    }

    private fun updateActiveFilterBadge() {
        val parts = mutableListOf<String>()
        val house = viewModel.selectedHouseType.value
        if (!house.isNullOrBlank() && house != "Semua Tipe") parts.add(house)
        val (minP, maxP) = viewModel.priceRange.value ?: Pair(null, null)
        if (minP != null || maxP != null) {
            parts.add(
                when {
                    maxP == 3_000_000L -> "< 3 Jt"
                    minP == 3_000_000L -> "3-6 Jt"
                    else -> "> 6 Jt"
                }
            )
        }
        val sort = viewModel.selectedSort.value
        if (!sort.isNullOrBlank() && sort != "default") {
            parts.add(
                when (sort) {
                    "price_asc" -> "Termurah"
                    "price_desc" -> "Termahal"
                    "rating" -> "Top Rating"
                    "newest" -> "Terbaru"
                    else -> ""
                }
            )
        }

        if (parts.isEmpty()) {
            binding.tvActiveFilterInfo.visibility = View.GONE
        } else {
            binding.tvActiveFilterInfo.visibility = View.VISIBLE
            binding.tvActiveFilterInfo.text = parts.filter { it.isNotBlank() }.joinToString(" • ")
        }
    }

    private fun renderBannerPromos(promos: List<Promo>) {
        val container = binding.layoutBannerPromos
        container.removeAllViews()
        val displayPromos = if (promos.isNotEmpty()) promos else listOf(
            Promo(code = "CLUSTERBARU", title = "Diskon 10%"),
            Promo(code = "RUMAHBARU", title = "Cashback 15%"),
            Promo(code = "GRATISRAKIT", title = "Potongan 200rb")
        )
        val density = resources.displayMetrics.density
        displayPromos.forEachIndexed { idx, promo ->
            val pill = TextView(requireContext()).apply {
                text = "Promo: ${promo.code}"
                setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                textSize = 11f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setBackgroundResource(R.drawable.bg_liquid_glass_pill)
                backgroundTintList = android.content.res.ColorStateList.valueOf(0x3DFFFFFF.toInt())
                setPadding((10 * density).toInt(), (5 * density).toInt(), (10 * density).toInt(), (5 * density).toInt())
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                if (idx > 0) lp.marginStart = (8 * density).toInt()
                layoutParams = lp
                setOnClickListener {
                    val cm = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Promo Code", promo.code))
                    Snackbar.make(
                        binding.root,
                        "Kode ${promo.code} disalin (${promo.title})",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
            container.addView(pill)
        }
    }

    private fun showSkeleton(show: Boolean) {
        if (show) {
            binding.layoutCatalogSkeleton.visibility = View.VISIBLE
            binding.rvFurnitureCatalog.visibility = View.GONE
            if (skeletonAnimator == null) {
                skeletonAnimator = ObjectAnimator.ofFloat(binding.layoutCatalogSkeleton, "alpha", 0.45f, 1f).apply {
                    duration = 650
                    repeatMode = ValueAnimator.REVERSE
                    repeatCount = ValueAnimator.INFINITE
                }
            }
            skeletonAnimator?.start()
        } else {
            skeletonAnimator?.cancel()
            binding.layoutCatalogSkeleton.alpha = 1f
            binding.layoutCatalogSkeleton.visibility = View.GONE
            binding.rvFurnitureCatalog.visibility = View.VISIBLE
        }
    }

    private fun observeViewModel() {
        viewModel.wishlistIds.observe(viewLifecycleOwner) { ids ->
            catalogAdapter.updateWishlistIds(ids)
            bundleAdapter.updateWishlistIds(ids)
        }

        orderViewModel.promosState.observe(viewLifecycleOwner) { resource ->
            if (resource is Resource.Success) {
                renderBannerPromos(resource.data ?: emptyList())
            }
        }

        viewModel.furnitureList.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshCatalog.isRefreshing = false
            when (resource) {
                is Resource.Loading -> {
                    showSkeleton(true)
                    binding.layoutEmptyCatalog.visibility = View.GONE
                }
                is Resource.Success -> {
                    showSkeleton(false)
                    val list = resource.data ?: emptyList()
                    catalogAdapter.submitList(list)
                    binding.layoutEmptyCatalog.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE

                    val bundles = list.filter { it.isBundle }
                    val showBundleSection = bundles.isNotEmpty() &&
                        (viewModel.selectedCategory.value == "Semua") &&
                        binding.etSearchFurniture.text.isNullOrBlank()
                    binding.layoutBundleSection.visibility = if (showBundleSection) View.VISIBLE else View.GONE
                    if (showBundleSection) {
                        bundleAdapter.submitList(bundles)
                    }
                }
                is Resource.Error -> {
                    showSkeleton(false)
                    Toast.makeText(
                        requireContext(),
                        resource.message ?: "Gagal memuat katalog furnitur",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        skeletonAnimator?.cancel()
        skeletonAnimator = null
        super.onDestroyView()
        _binding = null
    }
}
