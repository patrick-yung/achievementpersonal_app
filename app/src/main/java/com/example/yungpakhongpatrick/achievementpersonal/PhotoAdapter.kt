package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.yungpakhongpatrick.achievementpersonal.R

class PhotoAdapter : RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    private val photoUris = mutableListOf<String>()
    private var showNumbers = true

    fun updatePhotos(newPhotos: List<String>, showNumbers: Boolean = true) {
        photoUris.clear()
        photoUris.addAll(newPhotos)
        this.showNumbers = showNumbers
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_photo, parent, false)
        return PhotoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        holder.bind(photoUris[position], position, showNumbers)
    }

    override fun getItemCount() = photoUris.size

    inner class PhotoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val photoThumbnail: ImageView = itemView.findViewById(R.id.photoThumbnail)
        private val photoNumber: TextView = itemView.findViewById(R.id.photoNumber)

        fun bind(photoUri: String, position: Int, showNumbers: Boolean) {
            // Load image using Glide or similar library
            try {
                Glide.with(itemView.context)
                    .load(photoUri)
                    .centerCrop()
                    .into(photoThumbnail)
            } catch (e: Exception) {
                // If Glide is not available, use a placeholder
                photoThumbnail.setImageResource(android.R.drawable.ic_menu_camera)
            }

            if (showNumbers) {
                photoNumber.visibility = View.VISIBLE
                photoNumber.text = (position + 1).toString()
            } else {
                photoNumber.visibility = View.GONE
            }
        }
    }
}