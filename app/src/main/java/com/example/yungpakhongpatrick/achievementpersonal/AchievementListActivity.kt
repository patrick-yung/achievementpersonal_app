package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

import android.R
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.yungpakhongpatrick.achievementpersonal.databinding.ActivityAchievementListBinding

class AchievementListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAchievementListBinding
    private lateinit var achievementAdapter: AchievementAdapter

    // Register for activity result from CameraActivity
    // In the cameraResultLauncher callback in AchievementListActivity.kt:
    private val cameraResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val achievementId = data?.getIntExtra("achievement_id", -1) ?: -1
            val completed = data?.getBooleanExtra("completed", false) ?: false
            val photosTaken = data?.getIntExtra("photos_taken", 0) ?: 0
            val photoUris = data?.getStringArrayExtra("photo_uris") ?: emptyArray()

            if (achievementId != -1) {
                // Find and update the achievement using the adapter's getter method
                val currentAchievements = achievementAdapter.getCurrentAchievements()
                val updatedAchievements = currentAchievements.map { achievement ->
                    if (achievement.id == achievementId) {
                        // You'll need to update your Achievement model to store photo URIs
                        // For now, we'll create a custom copy
                        achievement.copy(
                            isCompleted = completed,
                            currentCount = photosTaken
                            // Note: You need to add a photoUris field to your Achievement model
                        )
                    } else {
                        achievement
                    }
                }

                achievementAdapter.updateAchievements(updatedAchievements)

                if (completed) {
                    Toast.makeText(
                        this,
                        "Achievement completed! $photosTaken photo(s) taken.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } else if (result.resultCode == RESULT_CANCELED) {
            Toast.makeText(this, "Camera operation cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAchievementListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get data passed from HomeActivity
        val categoryId = intent.getIntExtra("CATEGORY_ID", 1)
        val categoryTitle = intent.getStringExtra("CATEGORY_TITLE") ?: "Achievements"
        val categoryType = intent.getStringExtra("CATEGORY_TYPE") ?: "BASIC"

        // Setup toolbar
        binding.toolbar.title = categoryTitle
        binding.toolbar.setNavigationOnClickListener {
            finish() // Go back to HomeActivity
        }

        // Setup RecyclerView
        setupRecyclerView()
        loadAchievements(categoryId, CategoryType.valueOf(categoryType))
    }

    private fun setupRecyclerView() {
        // Create the adapter first
        achievementAdapter = AchievementAdapter()

        achievementAdapter.onCheckChangeListener = { achievement, isChecked ->
            // Show feedback
            val message = if (isChecked) {
                "✓ ${achievement.title} completed!"
            } else {
                "○ ${achievement.title} unchecked"
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }

        achievementAdapter.onCameraAchievementClickListener = { achievement ->
            // Launch CameraActivity for camera achievements
            val intent = Intent(this, CameraActivity::class.java)
            intent.putExtra(CameraActivity.EXTRA_ACHIEVEMENT_ID, achievement.id)
            intent.putExtra(CameraActivity.EXTRA_ACHIEVEMENT_TITLE, achievement.title)
            intent.putExtra(CameraActivity.EXTRA_REQUIRED_COUNT, achievement.requiredCount)
            cameraResultLauncher.launch(intent)
        }

        binding.achievementsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.achievementsRecyclerView.adapter = achievementAdapter
    }

    private fun loadAchievements(categoryId: Int, categoryType: CategoryType) {
        val achievements = when (categoryType) {
            CategoryType.PHOTO -> getPhotoAchievements(categoryId)
            else -> getDefaultAchievements(categoryId)
        }

        achievementAdapter.updateAchievements(achievements)
    }

    private fun getDefaultAchievements(categoryId: Int): List<Achievement> {
        return listOf(
            Achievement(
                id = 1,
                title = "Wake up before 7 AM",
                description = "Complete for 30 days",
                categoryId = categoryId,
                iconResId = R.drawable.ic_lock_idle_alarm,
                isCompleted = false,
                type = AchievementType.CHECKBOX
            ),
            Achievement(
                id = 2,
                title = "Drink 2L water daily",
                description = "Hydration goal",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_compass,
                isCompleted = false,
                type = AchievementType.CHECKBOX
            ),
            Achievement(
                id = 3,
                title = "Read 20 pages",
                description = "Daily reading habit",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_edit,
                isCompleted = true,
                type = AchievementType.CHECKBOX
            ),
            Achievement(
                id = 4,
                title = "Exercise 30 minutes",
                description = "Daily workout",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_camera,
                isCompleted = false,
                type = AchievementType.CHECKBOX
            ),
            Achievement(
                id = 5,
                title = "Meditate 10 minutes",
                description = "Mindfulness practice",
                categoryId = categoryId,
                iconResId = R.drawable.ic_dialog_info,
                isCompleted = false,
                type = AchievementType.CHECKBOX
            )
        )
    }

    private fun getPhotoAchievements(categoryId: Int): List<Achievement> {
        return listOf(
            Achievement(
                id = 101,
                title = "Golden Hour Photographer",
                description = "Take photos during golden hour",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_camera,
                isCompleted = false,
                type = AchievementType.CAMERA,
                requiredCount = 3
            ),
            Achievement(
                id = 102,
                title = "Portrait Master",
                description = "Take portrait photos",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_camera,
                isCompleted = false,
                type = AchievementType.CAMERA,
                requiredCount = 5
            ),
            Achievement(
                id = 103,
                title = "Landscape Explorer",
                description = "Capture different landscapes",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_camera,
                isCompleted = false,
                type = AchievementType.CAMERA,
                requiredCount = 3
            ),
            Achievement(
                id = 104,
                title = "Macro Magic",
                description = "Take a close-up photo",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_camera,
                isCompleted = false,
                type = AchievementType.CAMERA,
                requiredCount = 1
            ),
            Achievement(
                id = 105,
                title = "Street Photography",
                description = "Capture street scenes",
                categoryId = categoryId,
                iconResId = R.drawable.ic_menu_camera,
                isCompleted = false,
                type = AchievementType.CAMERA,
                requiredCount = 5
            )
        )
    }
}
