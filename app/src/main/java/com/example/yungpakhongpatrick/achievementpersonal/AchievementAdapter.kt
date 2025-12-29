package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.yungpakhongpatrick.achievementpersonal.R

class AchievementAdapter : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {

    private val achievements = mutableListOf<Achievement>()
    var onCheckChangeListener: ((Achievement, Boolean) -> Unit)? = null
    var onCameraAchievementClickListener: ((Achievement) -> Unit)? = null

    // Store expanded state for each achievement
    private val expandedStates = mutableMapOf<Int, Boolean>()

    fun updateAchievements(newAchievements: List<Achievement>) {
        achievements.clear()
        achievements.addAll(newAchievements)

        // Initialize expanded states for completed camera achievements
        newAchievements.forEach { achievement ->
            if (achievement.type == AchievementType.CAMERA && achievement.isCompleted) {
                expandedStates[achievement.id] = expandedStates[achievement.id] ?: false
            }
        }

        notifyDataSetChanged()
    }

    // Add this getter method
    fun getCurrentAchievements(): List<Achievement> {
        return achievements.toList()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AchievementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_achievement, parent, false)
        return AchievementViewHolder(view)
    }

    override fun onBindViewHolder(holder: AchievementViewHolder, position: Int) {
        holder.bind(achievements[position])
    }

    override fun getItemCount() = achievements.size

    inner class AchievementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.achievementIcon)
        private val title: TextView = itemView.findViewById(R.id.achievementTitle)
        private val description: TextView = itemView.findViewById(R.id.achievementDescription)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBox)
        private val cameraIcon: ImageView = itemView.findViewById(R.id.achievementCameraIcon)
        private val photoContainer: LinearLayout = itemView.findViewById(R.id.photoContainer)
        private val photosRecyclerView: RecyclerView = itemView.findViewById(R.id.photosRecyclerView)
        private val expandCollapseButton: ImageView = itemView.findViewById(R.id.expandCollapseButton)
        private val tvPhotosLabel: TextView = itemView.findViewById(R.id.tvPhotosLabel)

        private lateinit var photoAdapter: PhotoAdapter

        init {
            // Setup photos RecyclerView
            photosRecyclerView.layoutManager = LinearLayoutManager(
                itemView.context,
                LinearLayoutManager.HORIZONTAL,
                false
            )
            photoAdapter = PhotoAdapter()
            photosRecyclerView.adapter = photoAdapter

            // Setup expand/collapse button click
            expandCollapseButton.setOnClickListener {
                val achievement = achievements[adapterPosition]
                val isExpanded = expandedStates[achievement.id] ?: false
                expandedStates[achievement.id] = !isExpanded
                updatePhotoVisibility(achievement)
            }
        }

        fun bind(achievement: Achievement) {
            icon.setImageResource(achievement.iconResId)
            title.text = achievement.title

            // Update description based on achievement type
            val descriptionText = if (achievement.type == AchievementType.CAMERA) {
                if (achievement.isCompleted) {
                    "${achievement.description} ✓ (${achievement.currentCount}/${achievement.requiredCount})"
                } else {
                    "${achievement.description} (${achievement.currentCount}/${achievement.requiredCount})"
                }
            } else {
                achievement.description
            }
            description.text = descriptionText

            // Show/hide camera icon based on achievement type
            if (achievement.type == AchievementType.CAMERA) {
                cameraIcon.visibility = View.VISIBLE
                checkBox.visibility = View.GONE

                // Show photo container and expand button if achievement is completed
                if (achievement.isCompleted && achievement.currentCount > 0) {
                    updatePhotoVisibility(achievement)

                    // Update photos label
                    tvPhotosLabel.text = "📷 ${achievement.currentCount} Photo(s) Taken:"

                    // Generate sample photo URIs (in real app, you would store actual URIs)
                    val photoUris = generatePhotoUris(achievement)
                    photoAdapter.updatePhotos(photoUris)
                } else {
                    photoContainer.visibility = View.GONE
                    expandCollapseButton.visibility = View.GONE
                }

                // Apply strikethrough if completed
                updateAppearance(achievement.isCompleted)

                // Make entire item clickable for camera achievements (only if not completed)
                if (!achievement.isCompleted) {
                    itemView.setOnClickListener {
                        onCameraAchievementClickListener?.invoke(achievement)
                    }
                } else {
                    itemView.setOnClickListener(null)
                    itemView.isClickable = false
                }
            } else {
                cameraIcon.visibility = View.GONE
                checkBox.visibility = View.VISIBLE
                photoContainer.visibility = View.GONE
                expandCollapseButton.visibility = View.GONE

                // Set checkbox state WITHOUT triggering listener during binding
                checkBox.setOnCheckedChangeListener(null)
                checkBox.isChecked = achievement.isCompleted

                // Apply strikethrough and opacity based on completion
                updateAppearance(achievement.isCompleted)

                // Set checkbox click listener for regular achievements
                checkBox.setOnCheckedChangeListener { _, isChecked ->
                    // Update the achievement
                    val updatedAchievement = achievement.copy(isCompleted = isChecked)
                    achievements[adapterPosition] = updatedAchievement

                    // Update appearance immediately
                    updateAppearance(isChecked)

                    // Notify listener
                    onCheckChangeListener?.invoke(updatedAchievement, isChecked)
                }

                // Reset item click listener for non-camera achievements
                itemView.setOnClickListener(null)
            }
        }

        private fun updatePhotoVisibility(achievement: Achievement) {
            val isExpanded = expandedStates[achievement.id] ?: false

            if (achievement.isCompleted && achievement.currentCount > 0) {
                expandCollapseButton.visibility = View.VISIBLE
                photoContainer.visibility = if (isExpanded) View.VISIBLE else View.GONE

                // Update expand/collapse icon
                val iconRes = if (isExpanded) {
                    android.R.drawable.arrow_up_float // Or create your own icon
                } else {
                    android.R.drawable.arrow_down_float
                }
                expandCollapseButton.setImageResource(iconRes)
            } else {
                photoContainer.visibility = View.GONE
                expandCollapseButton.visibility = View.GONE
            }
        }

        private fun generatePhotoUris(achievement: Achievement): List<String> {
            // In a real app, you would retrieve actual photo URIs from storage
            // For now, we'll generate sample data
            val photoUris = mutableListOf<String>()

            // You can use placeholder images or sample URIs
            for (i in 1..achievement.currentCount) {
                // This is a placeholder - in real app, store actual photo URIs
                photoUris.add("photo_${achievement.id}_$i")
            }

            return photoUris
        }

        private fun updateAppearance(isCompleted: Boolean) {
            if (isCompleted) {
                // Apply strikethrough for completed items
                title.paintFlags = title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                description.paintFlags = description.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                itemView.alpha = 0.6f
            } else {
                // Remove strikethrough and restore opacity for unchecked items
                title.paintFlags = title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                description.paintFlags = description.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                itemView.alpha = 1.0f
            }
        }
    }
}