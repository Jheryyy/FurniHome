package com.example.penjualanfurnitureperumahan.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.penjualanfurnitureperumahan.databinding.ActivityWishlistBinding
import com.example.penjualanfurnitureperumahan.repository.CartRepository
import com.example.penjualanfurnitureperumahan.ui.adapter.FurnitureAdapter
import com.example.penjualanfurnitureperumahan.utils.Resource
import com.example.penjualanfurnitureperumahan.viewmodel.FurnitureViewModel
import com.example.penjualanfurnitureperumahan.viewmodel.ViewModelFactory

class WishlistActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWishlistBinding
    private val viewModel: FurnitureViewModel by viewModels { ViewModelFactory(this) }
    private lateinit var adapter: FurnitureAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWishlistBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarWishlist.setNavigationOnClickListener { finish() }

        adapter = FurnitureAdapter(
            onItemClick = { furniture ->
                startActivity(
                    Intent(this, DetailActivity::class.java).apply {
                        putExtra(DetailActivity.EXTRA_FURNITURE, furniture)
                    }
                )
            },
            onQuickAddClick = { furniture ->
                CartRepository.getInstance(this).addToCart(furniture, 1)
                Toast.makeText(this, "${furniture.name} masuk keranjang", Toast.LENGTH_SHORT).show()
            },
            onWishlistClick = { furniture ->
                viewModel.toggleWishlist(furniture) {
                    Toast.makeText(this, "${furniture.name} dihapus dari favorit", Toast.LENGTH_SHORT).show()
                }
            }
        )

        binding.rvWishlist.apply {
            layoutManager = GridLayoutManager(this@WishlistActivity, 2)
            adapter = this@WishlistActivity.adapter
        }

        binding.swipeRefreshWishlist.setOnRefreshListener {
            viewModel.loadWishlist()
        }

        viewModel.wishlistIds.observe(this) { ids ->
            adapter.updateWishlistIds(ids)
        }

        viewModel.wishlistState.observe(this) { resource ->
            binding.swipeRefreshWishlist.isRefreshing = false
            if (resource is Resource.Success) {
                val list = resource.data ?: emptyList()
                adapter.submitList(list)
                binding.layoutEmptyWishlist.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadWishlist()
    }
}
