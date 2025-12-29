package com.example.yungpakhongpatrick.achievementpersonal

import android.R
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal.AchievementCategory
import com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal.AchievementListActivity
import com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal.CategoryAdapter
import com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal.CategoryType
import com.example.yungpakhongpatrick.achievementpersonal.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var categoryAdapter: CategoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize View Binding
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        loadCategories()
    }

    private fun setupToolbar() {
        // Set toolbar title if you have one
        binding.toolbar.title = "Achievement Categories"
    }

    private fun setupRecyclerView() {
        // Initialize adapter
        categoryAdapter = CategoryAdapter { category ->
            // Create intent for AchievementListActivity
            val intent = Intent(this@HomeActivity, AchievementListActivity::class.java)

            // Use correct putExtra method
            intent.putExtra("CATEGORY_ID", category.id)
            intent.putExtra("CATEGORY_TITLE", category.title)
            intent.putExtra("CATEGORY_TYPE", category.type.name)

            startActivity(intent)
        }

        // Set adapter to RecyclerView
        binding.categoriesRecyclerView.adapter = categoryAdapter

        // Use GridLayoutManager for 2 columns (matches your layout)
        binding.categoriesRecyclerView.layoutManager = GridLayoutManager(this, 2)
    }

    private fun loadCategories() {
        // Sample data - use correct icon resource IDs
        val categories = listOf(
            AchievementCategory(
                id = 1,
                title = "Basic",
                iconResId = R.drawable.ic_dialog_info,
                description = "Fundamental life achievements",
                totalAchievements = 8,
                completedAchievements = 5,
                type = CategoryType.BASIC
            ),
            AchievementCategory(
                id = 2,
                title = "Daily",
                iconResId = R.drawable.ic_menu_my_calendar,
                description = "Daily habit achievements",
                totalAchievements = 12,
                completedAchievements = 3,
                type = CategoryType.DAILY
            ),
            AchievementCategory(
                id = 3,
                title = "Fitness",
                iconResId = R.drawable.ic_menu_camera,
                description = "Health and fitness goals",
                totalAchievements = 10,
                completedAchievements = 2,
                type = CategoryType.FITNESS
            ),
            AchievementCategory(
                id = 4,
                title = "Photo",
                iconResId = R.drawable.ic_menu_camera,
                description = "Photography and picture achievements",
                totalAchievements = 6,
                completedAchievements = 1,
                type = CategoryType.PHOTO
            )
        )

        // Update adapter with categories
        categoryAdapter.updateCategories(categories)
    }
}