package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.yungpakhongpatrick.achievementpersonal.R

class CategoryAdapter(
    // A function that will be called when a category is clicked
    private val onCategoryClick: (AchievementCategory) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    private val categories = mutableListOf<AchievementCategory>()

    // Updates the list of categories and refreshes the RecyclerView
    fun updateCategories(newCategories: List<AchievementCategory>) {
        categories.clear()
        categories.addAll(newCategories)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.bind(category)
        // Set the click listener on the item view
        holder.itemView.setOnClickListener {
            onCategoryClick(category)
        }
    }

    override fun getItemCount() = categories.size

    // ViewHolder holds the references to the views in each item layout
    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val icon: ImageView = itemView.findViewById(R.id.categoryIcon)
        private val title: TextView = itemView.findViewById(R.id.categoryTitle)
        private val count: TextView = itemView.findViewById(R.id.achievementCount)
        private val progressBar: ProgressBar = itemView.findViewById(R.id.categoryProgress)

        fun bind(category: AchievementCategory) {
            icon.setImageResource(category.iconResId)
            title.text = category.title
            count.text = "${category.completedAchievements}/${category.totalAchievements} completed"

            val progress = if (category.totalAchievements > 0) {
                (category.completedAchievements * 100 / category.totalAchievements)
            } else 0
            progressBar.progress = progress
        }
    }
}
