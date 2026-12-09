package com.example.penjualanfurnitureperumahan.ui.fragment

import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.FragmentProfileBinding
import com.example.penjualanfurnitureperumahan.ui.activity.AdminDashboardActivity
import com.example.penjualanfurnitureperumahan.ui.activity.EditProfileActivity
import com.example.penjualanfurnitureperumahan.ui.activity.LoginActivity
import com.example.penjualanfurnitureperumahan.ui.activity.SettingsActivity
import com.example.penjualanfurnitureperumahan.ui.activity.WishlistActivity
import com.example.penjualanfurnitureperumahan.viewmodel.AuthViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.net.URLEncoder

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels { ViewModelFactory(requireContext()) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadUserData()
        setupMenuListeners()

        binding.btnLogout.setOnClickListener { showLogoutConfirmation() }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    private fun loadUserData() {
        val user = viewModel.getCurrentUser()
        if (user != null) {
            binding.tvProfileName.text = user.name
            binding.tvProfileEmail.text = user.email
            binding.tvProfilePhone.text = user.phone
            binding.tvProfileAddress.text = user.housingAddress

            val isAdmin = user.role.equals("admin", ignoreCase = true)
            binding.cardAdminEntry.visibility = if (isAdmin) View.VISIBLE else View.GONE
            if (isAdmin) {
                binding.tvProfileRoleBadge.text = "Administrator FurniHome"
                binding.tvProfileRoleBadge.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.badge_bundle_bg))
                binding.tvProfileRoleBadge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.badge_bundle_text)
                )
            } else {
                binding.tvProfileRoleBadge.text = "Penghuni Terverifikasi"
                binding.tvProfileRoleBadge.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.badge_verified_bg))
                binding.tvProfileRoleBadge.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.badge_verified_text)
                )
            }
            binding.tvDemoBadge.visibility = View.GONE
        }
    }

    private fun setupMenuListeners() {
        binding.cardAdminEntry.setOnClickListener {
            startActivity(Intent(requireContext(), AdminDashboardActivity::class.java))
        }

        val openEditProfile: (View) -> Unit = {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }
        binding.layoutEditProfile.setOnClickListener(openEditProfile)
        binding.tvQuickEditAddress.setOnClickListener(openEditProfile)

        binding.layoutWishlist.setOnClickListener {
            startActivity(Intent(requireContext(), WishlistActivity::class.java))
        }

        binding.layoutSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        binding.layoutHelp.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Layanan Bantuan & CS")
                .setIcon(R.drawable.ic_help_outline)
                .setMessage("Layanan Customer Service Khusus Perumahan:\n\n• WhatsApp: 0812-3456-7890\n• Jam Operasional: Setiap Hari (08.00 - 20.00 WIB)\n• Melayani konfirmasi pengiriman perumahan, survey ukuran ruangan, dan jadwal perakitan.")
                .setPositiveButton("Chat WhatsApp") { _, _ ->
                    val user = viewModel.getCurrentUser()
                    val msg = "Halo CS FurniHome, saya ${user?.name ?: "Penghuni"} (${user?.housingAddress ?: "-"}) membutuhkan bantuan."
                    val uri = Uri.parse("https://wa.me/6281234567890?text=${URLEncoder.encode(msg, "UTF-8")}")
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                    } catch (_: Exception) {
                        Toast.makeText(requireContext(), "WhatsApp tidak tersedia", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Tutup", null)
                .show()
        }

        binding.layoutWarranty.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Garansi & Pengiriman")
                .setIcon(R.drawable.ic_shield_check)
                .setMessage("Kebijakan Khusus Penghuni Perumahan:\n\n1. Garansi Rangka & Busa 5 Tahun untuk seluruh produk sofa dan kasur.\n2. Gratis pengiriman langsung ke alamat blok rumah Anda.\n3. Tim instalasi kami merakit furnitur di lokasi hingga siap pakai tanpa biaya tambahan.")
                .setPositiveButton("Mengerti", null)
                .show()
        }

        binding.layoutAbout.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tentang FurniHome")
                .setIcon(R.drawable.ic_info)
                .setMessage("FurniHome v2.0.0\n\nAplikasi katalog & pemesanan furnitur modern khusus hunian perumahan. Mendukung mode gelap, multi-bahasa, cek ukuran ruangan, wishlist, voucher cluster, serta Console Admin terpadu.")
                .setPositiveButton("Tutup", null)
                .show()
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Keluar Akun")
            .setIcon(R.drawable.ic_logout)
            .setMessage("Apakah Anda yakin ingin keluar dari akun Anda?")
            .setPositiveButton("Keluar") { _, _ ->
                viewModel.logout()
                val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
