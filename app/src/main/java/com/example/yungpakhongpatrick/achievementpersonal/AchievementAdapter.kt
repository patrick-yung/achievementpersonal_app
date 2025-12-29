package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.yungpakhongpatrick.achievementpersonal.R

class AchievementAdapter : RecyclerView.Adapter<AchievementAdapter.AchievementViewHolder>() {

    private val achievements = mutableListOf<Achievement>()
    var onCheckChangeListener: ((Achievement, Boolean) -> Unit)? = null
    var onCameraAchievementClickListener: ((Achievement) -> Unit)? = null

    fun updateAchievements(newAchievements: List<Achievement>) {
        achievements.clear()
        achievements.addAll(newAchievements)
        notifyDataSetChanged()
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

        fun bind(achievement: Achievement) {
            icon.setImageResource(achievement.iconResId)
            title.text = achievement.title

            // Update description based on achievement type
            val descriptionText = if (achievement.type == AchievementType.CAMERA && achievement.requiredCount > 1) {
                "${achievement.description} (${achievement.currentCount}/${achievement.requiredCount})"
            } else {
                achievement.description
            }
            description.text = descriptionText

            // Show/hide camera icon based on achievement type
            if (achievement.type == AchievementType.CAMERA) {
                cameraIcon.visibility = View.VISIBLE
                checkBox.visibility = View.GONE

                // Make entire item clickable for camera achievements
                itemView.setOnClickListener {
                    onCameraAchievementClickListener?.invoke(achievement)
                }
            } else {
                cameraIcon.visibility = View.GONE
                checkBox.visibility = View.VISIBLE

                // Regular checkbox logic
                checkBox.setOnCheckedChangeListener { _, isChecked ->
                    // Handle checkbox changes
                }

                // Reset item click listener for non-camera achievements
                itemView.setOnClickListener(null)
            }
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