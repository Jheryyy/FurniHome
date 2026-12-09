package com.example.penjualanfurnitureperumahan.ui.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ActivityCheckoutBinding
import com.example.penjualanfurnitureperumahan.model.CartItem
import com.example.penjualanfurnitureperumahan.model.Promo
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.utils.Constants
import com.example.penjualanfurnitureperumahan.utils.CurrencyFormatter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.utils.SessionManager
import com.example.penjualanfurnitureperumahan.viewmodel.OrderViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCheckoutBinding
    private val viewModel: OrderViewModel by viewModels { ViewModelFactory(this) }

    private var cartItems: List<CartItem> = emptyList()
    private var subtotal: Long = 0
    private var appliedPromo: Promo? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCheckoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val cartRepo = CartRepository.getInstance(this)
        cartItems = cartRepo.cartItems.value
        subtotal = cartRepo.getSubtotal()

        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Keranjang belanja kosong", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
        setupListeners()
        observeViewModel()
        viewModel.loadPromos()
    }

    private fun setupViews() {
        binding.toolbarCheckout.setNavigationOnClickListener { finish() }

        val user = SessionManager(this).getUser()
        if (user != null) {
            binding.etShippingAddress.setText(user.housingAddress)
        }

        // Default delivery date = tomorrow
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
        val fmt = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        binding.etDeliveryDate.setText(fmt.format(cal.time))

        val summaryText = cartItems.joinToString("\n") {
            val variantTag = if (!it.variant.isNullOrBlank()) " [${it.variant}]" else ""
            "• ${it.furniture.name}$variantTag (${it.quantity}x) - ${CurrencyFormatter.formatRupiah(it.subtotal)}"
        }
        binding.tvCheckoutItemsSummary.text = summaryText
        updateTotals()
    }

    private fun updateTotals() {
        val discount = appliedPromo?.discountAmount ?: 0L
        val finalTotal = maxOf(0L, subtotal - discount)
        binding.tvCheckoutSubtotal.text = CurrencyFormatter.formatRupiah(subtotal)

        if (discount > 0L && appliedPromo != null) {
            binding.layoutCheckoutDiscount.visibility = View.VISIBLE
            binding.tvCheckoutPromoLabel.text = "Diskon (${appliedPromo?.code})"
            binding.tvCheckoutDiscount.text = "-${CurrencyFormatter.formatRupiah(discount)}"
        } else {
            binding.layoutCheckoutDiscount.visibility = View.GONE
        }
        binding.tvCheckoutTotal.text = CurrencyFormatter.formatRupiah(finalTotal)
    }

    private fun setupListeners() {
        binding.etDeliveryDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, 1) }
            val dialog = DatePickerDialog(
                this,
                { _, year, month, day ->
                    val picked = Calendar.getInstance().apply { set(year, month, day) }
                    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
                    binding.etDeliveryDate.setText(fmt.format(picked.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.minDate = System.currentTimeMillis()
            dialog.show()
        }

        binding.rgPaymentMethod.setOnCheckedChangeListener { _, checkedId ->
            binding.tvBankTransferHint.visibility =
                if (checkedId == R.id.rbTransfer) View.VISIBLE else View.GONE
        }

        binding.btnApplyPromo.setOnClickListener {
            val code = binding.etPromoCode.text?.toString()?.trim() ?: ""
            viewModel.checkPromo(code, subtotal)
        }

        binding.btnConfirmOrder.setOnClickListener {
            val address = binding.etShippingAddress.text?.toString()?.trim() ?: ""
            if (address.isBlank()) {
                binding.tilShippingAddress.error = "Alamat perumahan wajib diisi untuk pengiriman"
                return@setOnClickListener
            }
            binding.tilShippingAddress.error = null

            val notes = binding.etDeliveryNotes.text?.toString()?.trim()?.takeIf { it.isNotBlank() }
            val deliveryDate = binding.etDeliveryDate.text?.toString()?.trim()?.takeIf { it.isNotBlank() }
            val deliverySlot = if (binding.chipSlotAfternoon.isChecked) {
                "Siang (13:00 - 17:00)"
            } else {
                "Pagi (09:00 - 12:00)"
            }

            val paymentMethod = if (binding.rbTransfer.isChecked) {
                Constants.PAYMENT_TRANSFER
            } else {
                Constants.PAYMENT_COD
            }

            val user = SessionManager(this).getUser()
            val discount = appliedPromo?.discountAmount ?: 0L
            val finalTotal = maxOf(0L, subtotal - discount)

            viewModel.createOrder(
                userId = user?.id ?: 1,
                name = user?.name ?: "Penghuni Perumahan",
                phone = user?.phone ?: "081234567890",
                address = address,
                paymentMethod = paymentMethod,
                deliveryDate = deliveryDate,
                deliverySlot = deliverySlot,
                deliveryNotes = notes,
                promoCode = appliedPromo?.code,
                totalAmount = finalTotal,
                items = cartItems
            )
        }
    }

    private fun renderPromoSuggestions(promos: List<Promo>) {
        binding.chipGroupPromoSuggestions.removeAllViews()
        promos.forEach { promo ->
            val chip = Chip(this).apply {
                text = promo.code
                isCheckable = false
                setOnClickListener {
                    binding.etPromoCode.setText(promo.code)
                    viewModel.checkPromo(promo.code, subtotal)
                }
            }
            binding.chipGroupPromoSuggestions.addView(chip)
        }
    }

    private fun observeViewModel() {
        viewModel.promosState.observe(this) { resource ->
            if (resource is Resource.Success) {
                renderPromoSuggestions(resource.data ?: emptyList())
            }
        }

        viewModel.promoCheckState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.btnApplyPromo.isEnabled = false
                }
                is Resource.Success -> {
                    binding.btnApplyPromo.isEnabled = true
                    appliedPromo = resource.data
                    binding.tvPromoStatus.visibility = View.VISIBLE
                    binding.tvPromoStatus.setTextColor(ContextCompat.getColor(this, R.color.status_selesai_text))
                    binding.tvPromoStatus.text =
                        "Promo ${appliedPromo?.code} aktif! Hemat ${CurrencyFormatter.formatRupiah(appliedPromo?.discountAmount ?: 0)}"
                    updateTotals()
                }
                is Resource.Error -> {
                    binding.btnApplyPromo.isEnabled = true
                    appliedPromo = null
                    binding.tvPromoStatus.visibility = View.VISIBLE
                    binding.tvPromoStatus.setTextColor(ContextCompat.getColor(this, R.color.error))
                    binding.tvPromoStatus.text = resource.message ?: "Kode promo tidak valid"
                    updateTotals()
                }
                null -> {}
            }
        }

        viewModel.createOrderState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBarCheckout.visibility = View.VISIBLE
                    binding.btnConfirmOrder.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBarCheckout.visibility = View.GONE
                    binding.btnConfirmOrder.isEnabled = true
                    val orderId = resource.data ?: "ORD-${System.currentTimeMillis()}"
                    CartRepository.getInstance(this).clearCart()
                    showSuccessDialog(orderId)
                }
                is Resource.Error -> {
                    binding.progressBarCheckout.visibility = View.GONE
                    binding.btnConfirmOrder.isEnabled = true
                    Toast.makeText(this, resource.message ?: "Gagal memproses pesanan", Toast.LENGTH_LONG).show()
                }
                null -> {}
            }
        }
    }

    private fun showSuccessDialog(orderId: String) {
        val paymentMsg = if (binding.rbTransfer.isChecked) {
            "\n\nJangan lupa unggah bukti transfer di menu Riwayat Pesanan agar segera diproses."
        } else {
            ""
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Pesanan Berhasil Dikirim!")
            .setIcon(R.drawable.ic_check_circle)
            .setMessage(
                "Terima kasih telah memesan di FurniHome!\n\nID Pesanan: #$orderId\nJadwal Kirim: ${binding.etDeliveryDate.text}\nTim kami akan mengantarkan & merakit furnitur langsung ke rumah Anda.$paymentMsg"
            )
            .setCancelable(false)
            .setPositiveButton("Selesai") { _, _ ->
                viewModel.resetCreateOrderState()
                finish()
            }
            .show()
    }
}
