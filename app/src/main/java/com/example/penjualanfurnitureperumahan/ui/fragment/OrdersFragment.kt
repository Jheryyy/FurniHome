package com.example.penjualanfurnitureperumahan.ui.fragment

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.DialogOrderDetailBinding
import com.example.penjualanfurnitureperumahan.databinding.DialogWriteReviewBinding
import com.example.penjualanfurnitureperumahan.databinding.FragmentOrdersBinding
import com.example.penjualanfurnitureperumahan.model.Order
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.ui.adapter.OrderAdapter
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.viewmodel.FurnitureViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.OrderViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.ByteArrayOutputStream
import java.net.URLEncoder

class OrdersFragment : Fragment() {

    private var _binding: FragmentOrdersBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OrderViewModel by viewModels { ViewModelFactory(requireContext()) }
    private val furnitureViewModel: FurnitureViewModel by viewModels { ViewModelFactory(requireContext()) }

    private lateinit var adapter: OrderAdapter
    private var allOrders: List<Order> = emptyList()
    private var selectedStatus: String = "Semua"
    private var pendingUploadOrderId: String? = null
    private var activeOrderSheet: BottomSheetDialog? = null

    private val pickProofLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val orderId = pendingUploadOrderId ?: return@registerForActivityResult
        if (uri != null) {
            val base64 = encodeImageToBase64(uri)
            if (base64 != null) {
                viewModel.uploadPaymentProof(orderId, base64)
            } else {
                Toast.makeText(requireContext(), "Gagal membaca file gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrdersBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupStatusChips()
        observeViewModel()

        binding.swipeRefreshOrders.setOnRefreshListener { loadOrders() }
        loadOrders()
    }

    override fun onResume() {
        super.onResume()
        loadOrders()
    }

    private fun loadOrders() {
        val user = SessionManager(requireContext()).getUser()
        viewModel.loadOrders(user?.id)
    }

    private fun setupRecyclerView() {
        adapter = OrderAdapter { order -> showOrderDetailSheet(order) }
        binding.rvOrders.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@OrdersFragment.adapter
        }
    }

    private fun setupStatusChips() {
        binding.chipGroupOrderStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            selectedStatus = if (checkedIds.isEmpty()) {
                "Semua"
            } else {
                when (checkedIds.first()) {
                    R.id.chipOrderPending -> Constants.STATUS_PENDING
                    R.id.chipOrderDiproses -> Constants.STATUS_DIPROSES
                    R.id.chipOrderDikirim -> Constants.STATUS_DIKIRIM
                    R.id.chipOrderSelesai -> Constants.STATUS_SELESAI
                    R.id.chipOrderDibatalkan -> Constants.STATUS_DIBATALKAN
                    else -> "Semua"
                }
            }
            filterOrders()
        }
    }

    private fun filterOrders() {
        val filtered = if (selectedStatus == "Semua") {
            allOrders
        } else {
            allOrders.filter { it.status.equals(selectedStatus, ignoreCase = true) }
        }
        adapter.submitList(filtered)
        binding.layoutEmptyOrders.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showOrderDetailSheet(order: Order) {
        val sheet = BottomSheetDialog(requireContext())
        activeOrderSheet = sheet
        val sheetBinding = DialogOrderDetailBinding.inflate(layoutInflater)
        sheet.setContentView(sheetBinding.root)

        sheetBinding.tvDetailOrderId.text = getString(R.string.order_id_prefix, order.id)
        sheetBinding.tvDetailOrderDate.text = order.date
        sheetBinding.tvDetailOrderStatus.text = order.status

        val (bgColor, textColor) = when (order.status) {
            Constants.STATUS_PENDING -> Pair(R.color.status_pending_bg, R.color.status_pending_text)
            Constants.STATUS_DIPROSES -> Pair(R.color.status_diproses_bg, R.color.status_diproses_text)
            Constants.STATUS_DIKIRIM -> Pair(R.color.status_dikirim_bg, R.color.status_dikirim_text)
            Constants.STATUS_SELESAI -> Pair(R.color.status_selesai_bg, R.color.status_selesai_text)
            else -> Pair(R.color.status_dibatalkan_bg, R.color.status_dibatalkan_text)
        }
        sheetBinding.tvDetailOrderStatus.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(requireContext(), bgColor))
        sheetBinding.tvDetailOrderStatus.setTextColor(ContextCompat.getColor(requireContext(), textColor))

        // Timeline highlight
        if (order.status == Constants.STATUS_DIBATALKAN) {
            sheetBinding.layoutStatusTimeline.visibility = View.GONE
        } else {
            sheetBinding.layoutStatusTimeline.visibility = View.VISIBLE
            val stepIdx = when (order.status) {
                Constants.STATUS_PENDING -> 0
                Constants.STATUS_DIPROSES -> 1
                Constants.STATUS_DIKIRIM -> 2
                Constants.STATUS_SELESAI -> 3
                else -> 0
            }
            val activeColor = ContextCompat.getColor(requireContext(), R.color.primary)
            val inactiveColor = ContextCompat.getColor(requireContext(), R.color.text_hint)
            val steps = listOf(
                sheetBinding.stepPending,
                sheetBinding.stepDiproses,
                sheetBinding.stepDikirim,
                sheetBinding.stepSelesai
            )
            steps.forEachIndexed { idx, tv ->
                tv.setTextColor(if (idx <= stepIdx) activeColor else inactiveColor)
            }
        }

        sheetBinding.tvDetailOrderItems.text = if (order.items.isNotEmpty()) {
            order.items.joinToString("\n") {
                val variant = if (!it.variant.isNullOrBlank()) " [${it.variant}]" else ""
                "• ${it.furniture.name}$variant (${it.quantity}x) — ${CurrencyFormatter.formatRupiah(it.subtotal)}"
            }
        } else {
            "• 1 Item Furnitur Perumahan"
        }

        val sb = StringBuilder()
        sb.append("Alamat: ${order.shippingAddress}")
        if (!order.deliveryDate.isNullOrBlank()) {
            sb.append("\nJadwal Kirim: ${order.deliveryDate} (${order.deliverySlot ?: "Pagi"})")
        }
        if (!order.deliveryNotes.isNullOrBlank()) {
            sb.append("\nCatatan: ${order.deliveryNotes}")
        }
        sb.append("\nPembayaran: ${order.paymentMethod}")
        if (!order.promoCode.isNullOrBlank() && order.discountAmount > 0) {
            sb.append("\nPromo ${order.promoCode}: -${CurrencyFormatter.formatRupiah(order.discountAmount)}")
        }
        sheetBinding.tvDetailOrderShipping.text = sb.toString()
        sheetBinding.tvDetailOrderTotal.text = "Total: ${CurrencyFormatter.formatRupiah(order.totalAmount)}"

        // Proof upload section for Transfer Bank
        val isTransfer = order.paymentMethod.contains("Transfer", ignoreCase = true)
        if (isTransfer) {
            sheetBinding.layoutProofSection.visibility = View.VISIBLE
            if (!order.paymentProofUrl.isNullOrBlank()) {
                sheetBinding.tvProofNote.visibility = View.VISIBLE
                sheetBinding.tvProofNote.text = "Bukti transfer sudah diunggah"
                if (order.paymentProofUrl.startsWith("http")) {
                    sheetBinding.ivProofPreview.visibility = View.VISIBLE
                    Glide.with(this).load(order.paymentProofUrl).into(sheetBinding.ivProofPreview)
                }
            }
            val canUpload = order.status == Constants.STATUS_PENDING || order.status == Constants.STATUS_DIPROSES
            sheetBinding.btnUploadProof.visibility = if (canUpload) View.VISIBLE else View.GONE
            sheetBinding.btnUploadProof.setOnClickListener {
                pendingUploadOrderId = order.id
                com.example.penjualanfurnitureperumahan.FurniHomeApp.skipNextForegroundLock = true
                pickProofLauncher.launch("image/*")
            }
        }

        // Actions
        sheetBinding.btnCancelOrder.visibility =
            if (order.status == Constants.STATUS_PENDING) View.VISIBLE else View.GONE
        sheetBinding.btnCancelOrder.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Batalkan Pesanan?")
                .setMessage("Stok produk akan dikembalikan otomatis jika pesanan #${order.id} dibatalkan.")
                .setPositiveButton("Ya, Batalkan") { _, _ ->
                    viewModel.updateOrderStatus(order.id, Constants.STATUS_DIBATALKAN)
                }
                .setNegativeButton("Tidak", null)
                .show()
        }

        sheetBinding.btnCompleteOrder.visibility =
            if (order.status == Constants.STATUS_DIKIRIM) View.VISIBLE else View.GONE
        sheetBinding.btnCompleteOrder.setOnClickListener {
            viewModel.updateOrderStatus(order.id, Constants.STATUS_SELESAI)
        }

        sheetBinding.btnWriteOrderReview.visibility =
            if (order.status == Constants.STATUS_SELESAI && order.items.isNotEmpty()) View.VISIBLE else View.GONE
        sheetBinding.btnWriteOrderReview.setOnClickListener {
            val firstItem = order.items.firstOrNull()?.furniture ?: return@setOnClickListener
            showReviewDialog(firstItem.id, firstItem.name, order.id)
        }

        sheetBinding.btnReorderItems.setOnClickListener {
            val cartRepo = CartRepository.getInstance(requireContext())
            order.items.forEach { ci -> cartRepo.addToCart(ci.furniture, ci.quantity, ci.variant) }
            sheet.dismiss()
            Toast.makeText(requireContext(), "Item ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
            activity?.findViewById<BottomNavigationView>(R.id.bottomNavigation)?.selectedItemId = R.id.navigation_cart
        }

        sheetBinding.btnOrderWhatsapp.setOnClickListener {
            val msg = "Halo CS FurniHome, saya ingin menanyakan status pesanan #${order.id}."
            val uri = Uri.parse("https://wa.me/6281234567890?text=${URLEncoder.encode(msg, "UTF-8")}")
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "WhatsApp tidak tersedia. Hubungi 0812-3456-7890", Toast.LENGTH_SHORT).show()
            }
        }

        sheet.show()
    }

    private fun showReviewDialog(furnitureId: Int, furnitureName: String, orderId: String) {
        val dlgBinding = DialogWriteReviewBinding.inflate(layoutInflater)
        dlgBinding.tvReviewDialogTitle.text = "Ulas: $furnitureName"
        MaterialAlertDialogBuilder(requireContext())
            .setView(dlgBinding.root)
            .setPositiveButton("Kirim") { _, _ ->
                val rating = dlgBinding.ratingBarInput.rating.toInt().coerceIn(1, 5)
                val comment = dlgBinding.etReviewComment.text?.toString()?.trim() ?: ""
                furnitureViewModel.submitReview(furnitureId, orderId, rating, comment)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun encodeImageToBase64(uri: Uri): String? {
        return try {
            val stream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(stream)
            stream.close()
            if (original == null) return null
            val maxDim = 900
            val ratio = minOf(maxDim.toFloat() / original.width, maxDim.toFloat() / original.height, 1f)
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * ratio).toInt(),
                    (original.height * ratio).toInt(),
                    true
                )
            } else {
                original
            }
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, baos)
            "data:image/jpeg;base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            null
        }
    }

    private fun observeViewModel() {
        viewModel.ordersState.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshOrders.isRefreshing = false
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBarOrders.visibility = View.VISIBLE
                    binding.layoutEmptyOrders.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBarOrders.visibility = View.GONE
                    allOrders = resource.data ?: emptyList()
                    filterOrders()
                }
                is Resource.Error -> {
                    binding.progressBarOrders.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        resource.message ?: "Gagal memuat pesanan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        viewModel.updateStatusState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(requireContext(), resource.data ?: "Status diperbarui", Toast.LENGTH_SHORT).show()
                    activeOrderSheet?.dismiss()
                    loadOrders()
                    viewModel.resetActionStates()
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.message ?: "Gagal memperbarui status", Toast.LENGTH_SHORT).show()
                    viewModel.resetActionStates()
                }
                else -> {}
            }
        }

        viewModel.uploadProofState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(requireContext(), "Bukti transfer berhasil diunggah!", Toast.LENGTH_SHORT).show()
                    activeOrderSheet?.dismiss()
                    loadOrders()
                    viewModel.resetActionStates()
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.message ?: "Gagal unggah bukti transfer", Toast.LENGTH_SHORT).show()
                    viewModel.resetActionStates()
                }
                else -> {}
            }
        }

        furnitureViewModel.submitReviewState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Success -> {
                    Toast.makeText(requireContext(), "Ulasan tersimpan. Terima kasih!", Toast.LENGTH_SHORT).show()
                    furnitureViewModel.resetSubmitReviewState()
                }
                is Resource.Error -> {
                    Toast.makeText(requireContext(), resource.message ?: "Gagal mengirim ulasan", Toast.LENGTH_SHORT).show()
                    furnitureViewModel.resetSubmitReviewState()
                }
                else -> {}
            }
        }
    }

    override fun onDestroyView() {
        activeOrderSheet?.dismiss()
        activeOrderSheet = null
        super.onDestroyView()
        _binding = null
    }
}
