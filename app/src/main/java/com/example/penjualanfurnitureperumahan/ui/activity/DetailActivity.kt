package com.example.penjualanfurnitureperumahan.ui.activity

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ActivityDetailBinding
import com.example.penjualanfurnitureperumahan.databinding.DialogWriteReviewBinding
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.ui.adapter.ImageSliderAdapter
import com.example.penjualanfurnitureperumahan.ui.adapter.ReviewAdapter
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.FurnitureViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import java.net.URLEncoder
import java.util.Locale

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: FurnitureViewModel by viewModels { ViewModelFactory(this) }
    private lateinit var reviewAdapter: ReviewAdapter

    private var furniture: Furniture? = null
    private var selectedQuantity: Int = 1
    private var selectedVariant: String? = null
    private var isFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        furniture = intent.getSerializableExtra(EXTRA_FURNITURE) as? Furniture

        if (furniture == null) {
            Toast.makeText(this, "Data furnitur tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bindData()
        setupListeners()
        observeViewModel()

        furniture?.let {
            isFavorite = viewModel.isWishlisted(it.id)
            updateWishlistIcon()
            viewModel.loadReviews(it.id)
        }
    }

    private fun bindData() {
        val item = furniture ?: return

        binding.tvDetailName.text = item.name
        binding.tvDetailCategory.text = item.category
        binding.tvDetailHouseType.text = if (item.isBundle) "Paket Hemat" else item.houseType
        binding.tvDetailPrice.text = CurrencyFormatter.formatRupiah(item.price)
        binding.tvDetailDimensions.text = item.dimensions
        binding.tvDetailMaterial.text = item.material
        binding.tvDetailStock.text = if (item.stock > 0) "Tersedia: ${item.stock} unit" else "Stok Habis"
        binding.tvDetailDescription.text = item.description
        binding.tvDetailQuantity.text = selectedQuantity.toString()
        binding.tvDetailRating.text = String.format(Locale.US, "%.1f (%d)", item.ratingAvg, item.reviewCount)

        if (item.price >= 1_000_000L) {
            binding.tvDetailInstallment.visibility = View.VISIBLE
            binding.tvDetailInstallment.text =
                "Simulasi Cicilan 0%: ~${CurrencyFormatter.formatRupiah(item.price / 12L)}/bln (12x)"
        } else {
            binding.tvDetailInstallment.visibility = View.GONE
        }

        setupGallery(item)
        setupVariants(item)
        setupReviewsRecycler()
        evaluateRoomFit(3.0, 3.0)
    }

    private fun setupGallery(item: Furniture) {
        val images = item.galleryUrls.ifEmpty { listOf(item.imageUrl) }
        binding.vpDetailGallery.adapter = ImageSliderAdapter(images)
        renderGalleryDots(images.size, 0)
        binding.vpDetailGallery.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                renderGalleryDots(images.size, position)
            }
        })
    }

    private fun renderGalleryDots(count: Int, activeIndex: Int) {
        val container = binding.layoutGalleryDots
        container.removeAllViews()
        if (count <= 1) {
            container.visibility = View.GONE
            return
        }
        container.visibility = View.VISIBLE
        val density = resources.displayMetrics.density
        for (i in 0 until count) {
            val dot = ImageView(this).apply {
                val size = if (i == activeIndex) (8 * density).toInt() else (6 * density).toInt()
                val lp = LinearLayout.LayoutParams(size, size).apply {
                    marginStart = (4 * density).toInt()
                    marginEnd = (4 * density).toInt()
                }
                layoutParams = lp
                setImageResource(R.drawable.bg_status_badge)
                imageTintList = ColorStateList.valueOf(
                    if (i == activeIndex) 0xFFFFFFFF.toInt() else 0x80FFFFFF.toInt()
                )
            }
            container.addView(dot)
        }
    }

    private fun setupVariants(item: Furniture) {
        if (item.variants.isEmpty()) {
            binding.cardVariantSelector.visibility = View.GONE
            return
        }
        binding.cardVariantSelector.visibility = View.VISIBLE
        binding.chipGroupVariants.removeAllViews()
        selectedVariant = item.variants.first()

        item.variants.forEachIndexed { index, variantName ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = variantName
                isCheckable = true
                isChecked = index == 0
                setOnClickListener { selectedVariant = variantName }
            }
            binding.chipGroupVariants.addView(chip)
        }
    }

    private fun setupReviewsRecycler() {
        reviewAdapter = ReviewAdapter()
        binding.rvDetailReviews.apply {
            layoutManager = LinearLayoutManager(this@DetailActivity)
            adapter = reviewAdapter
        }
    }

    private fun evaluateRoomFit(roomLengthM: Double, roomWidthM: Double) {
        val item = furniture ?: return
        val nums = Regex("""\d+(\.\d+)?""").findAll(item.dimensions)
            .map { it.value.toDouble() }
            .toList()

        if (nums.size < 2) {
            binding.tvRoomFitResult.text = "Dimensi produk belum terstandar (${item.dimensions})."
            applyRoomFitColors(R.color.primary_container, R.color.primary_dark)
            return
        }

        val furnL = nums[0] / 100.0
        val furnW = nums[1] / 100.0

        val clearanceNormal = if (roomLengthM >= furnL && roomWidthM >= furnW) {
            minOf(roomLengthM - furnL, roomWidthM - furnW)
        } else -1.0

        val clearanceRotated = if (roomLengthM >= furnW && roomWidthM >= furnL) {
            minOf(roomLengthM - furnW, roomWidthM - furnL)
        } else -1.0

        val bestClearance = maxOf(clearanceNormal, clearanceRotated)

        when {
            bestClearance >= 0.60 -> {
                val cm = (bestClearance * 100).toInt()
                binding.tvRoomFitResult.text =
                    "Muat & Lega! Tersisa ruang gerak minimal $cm cm (${String.format(Locale.US, "%.2fx%.2fm", furnL, furnW)})."
                applyRoomFitColors(R.color.status_selesai_bg, R.color.status_selesai_text)
            }
            bestClearance >= 0.15 -> {
                val cm = (bestClearance * 100).toInt()
                binding.tvRoomFitResult.text =
                    "Muat & Pas di Ruangan. Tersisa celah $cm cm untuk penempatan."
                applyRoomFitColors(R.color.status_diproses_bg, R.color.status_diproses_text)
            }
            bestClearance >= 0.0 -> {
                binding.tvRoomFitResult.text =
                    "Muat tapi Sangat Mepet. Disarankan cek posisi pintu/jendela."
                applyRoomFitColors(R.color.status_pending_bg, R.color.status_pending_text)
            }
            else -> {
                binding.tvRoomFitResult.text =
                    "Tidak Muat di ${String.format(Locale.US, "%.1fx%.1fm", roomLengthM, roomWidthM)} (butuh ${String.format(Locale.US, "%.2fx%.2fm", furnL, furnW)})."
                applyRoomFitColors(R.color.status_dibatalkan_bg, R.color.status_dibatalkan_text)
            }
        }
    }

    private fun applyRoomFitColors(bgRes: Int, textRes: Int) {
        binding.tvRoomFitResult.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, bgRes))
        binding.tvRoomFitResult.setTextColor(ContextCompat.getColor(this, textRes))
    }

    private fun updateWishlistIcon() {
        binding.btnWishlist.setImageResource(
            if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
        )
        binding.btnWishlist.imageTintList = ColorStateList.valueOf(
            ContextCompat.getColor(this, if (isFavorite) R.color.error else R.color.primary_dark)
        )
    }

    private fun setupListeners() {
        val item = furniture ?: return

        binding.btnBack.setOnClickListener { finish() }

        binding.btnShare.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Rekomendasi Furnitur Perumahan:\n*${item.name}*\nHarga: ${CurrencyFormatter.formatRupiah(item.price)}\nSpesifikasi: ${item.dimensions}, Bahan: ${item.material}\nLihat koleksi lengkap di aplikasi FurniHome."
                )
            }
            startActivity(Intent.createChooser(shareIntent, "Bagikan Furnitur"))
        }

        binding.btnWishlist.setOnClickListener {
            viewModel.toggleWishlist(item) { saved ->
                isFavorite = saved
                updateWishlistIcon()
                Toast.makeText(
                    this,
                    if (saved) "Disimpan ke Favorit" else "Dihapus dari Favorit",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        binding.chipPreset36.setOnClickListener {
            binding.etRoomLength.setText("3.0")
            binding.etRoomWidth.setText("3.0")
            evaluateRoomFit(3.0, 3.0)
        }
        binding.chipPreset45.setOnClickListener {
            binding.etRoomLength.setText("3.5")
            binding.etRoomWidth.setText("4.0")
            evaluateRoomFit(3.5, 4.0)
        }
        binding.chipPreset60.setOnClickListener {
            binding.etRoomLength.setText("4.0")
            binding.etRoomWidth.setText("5.0")
            evaluateRoomFit(4.0, 5.0)
        }

        binding.btnCheckRoomFit.setOnClickListener {
            val l = binding.etRoomLength.text?.toString()?.toDoubleOrNull() ?: 0.0
            val w = binding.etRoomWidth.text?.toString()?.toDoubleOrNull() ?: 0.0
            if (l <= 0.0 || w <= 0.0) {
                Toast.makeText(this, "Masukkan panjang & lebar ruangan yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            evaluateRoomFit(l, w)
        }

        binding.btnAskWhatsapp.setOnClickListener {
            val msg = "Halo CS FurniHome, saya ingin konsultasi produk *${item.name}* (${selectedVariant ?: "standar"}) apakah cocok untuk rumah saya."
            val uri = Uri.parse("https://wa.me/6281234567890?text=${URLEncoder.encode(msg, "UTF-8")}")
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Exception) {
                Toast.makeText(this, "WhatsApp tidak terpasang. Hubungi 0812-3456-7890", Toast.LENGTH_LONG).show()
            }
        }

        binding.btnWriteReview.setOnClickListener { showWriteReviewDialog() }

        binding.btnDetailIncrease.setOnClickListener {
            if (selectedQuantity < item.stock) {
                selectedQuantity++
                binding.tvDetailQuantity.text = selectedQuantity.toString()
            } else {
                Toast.makeText(this, "Stok maksimal (${item.stock} unit)", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnDetailDecrease.setOnClickListener {
            if (selectedQuantity > 1) {
                selectedQuantity--
                binding.tvDetailQuantity.text = selectedQuantity.toString()
            }
        }

        binding.btnAddToCart.setOnClickListener {
            if (item.stock <= 0) {
                Toast.makeText(this, "Maaf, stok produk sedang habis", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CartRepository.getInstance(this).addToCart(item, selectedQuantity, selectedVariant)
            Snackbar.make(
                binding.detailRoot,
                "${item.name} (${selectedQuantity}x) masuk ke keranjang",
                Snackbar.LENGTH_SHORT
            ).setAction("Selesai") { finish() }.show()
        }

        binding.btnBuyNow.setOnClickListener {
            if (item.stock <= 0) {
                Toast.makeText(this, "Maaf, stok produk sedang habis", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            CartRepository.getInstance(this).addToCart(item, selectedQuantity, selectedVariant)
            startActivity(Intent(this, CheckoutActivity::class.java))
            finish()
        }
    }

    private fun showWriteReviewDialog() {
        val item = furniture ?: return
        val dialogBinding = DialogWriteReviewBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setPositiveButton("Kirim Ulasan") { _, _ ->
                val rating = dialogBinding.ratingBarInput.rating.toInt().coerceIn(1, 5)
                val comment = dialogBinding.etReviewComment.text?.toString()?.trim() ?: ""
                viewModel.submitReview(item.id, null, rating, comment)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.reviewsState.observe(this) { resource ->
            if (resource is Resource.Success) {
                val list = resource.data ?: emptyList()
                reviewAdapter.submitList(list)
                binding.tvEmptyReviews.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }

        viewModel.submitReviewState.observe(this) { resource ->
            when (resource) {
                is Resource.Success -> {
                    val res = resource.data
                    if (res != null) {
                        binding.tvDetailRating.text =
                            String.format(Locale.US, "%.1f (%d)", res.ratingAvg, res.reviewCount)
                    }
                    Toast.makeText(this, "Terima kasih atas ulasan Anda!", Toast.LENGTH_SHORT).show()
                    viewModel.resetSubmitReviewState()
                }
                is Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Gagal mengirim ulasan", Toast.LENGTH_SHORT).show()
                    viewModel.resetSubmitReviewState()
                }
                else -> {}
            }
        }
    }

    companion object {
        const val EXTRA_FURNITURE = "extra_furniture"
    }
}
