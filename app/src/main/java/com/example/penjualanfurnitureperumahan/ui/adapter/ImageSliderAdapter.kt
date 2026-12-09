package com.example.penjualanfurnitureperumahan.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.penjualanfurnitureperumahan.R
import com.example.penjualanfurnitureperumahan.databinding.ItemGalleryImageBinding

class ImageSliderAdapter(
    private val imageUrls: List<String>
) : RecyclerView.Adapter<ImageSliderAdapter.SlideViewHolder>() {

    inner class SlideViewHolder(private val binding: ItemGalleryImageBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(url: String) {
            Glide.with(binding.root.context)
                .load(url)
                .placeholder(R.drawable.ic_furniture_placeholder)
                .error(R.drawable.ic_furniture_placeholder)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(binding.ivGallerySlide)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SlideViewHolder {
        val binding = ItemGalleryImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return SlideViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SlideViewHolder, position: Int) {
        holder.bind(imageUrls[position])
    }

    override fun getItemCount(): Int = imageUrls.size
}
