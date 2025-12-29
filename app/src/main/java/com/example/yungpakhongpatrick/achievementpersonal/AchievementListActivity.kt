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
    private val cameraResultLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val data = result.data
            val achievementId = data?.getIntExtra("achievement_id", -1) ?: -1
            val completed = data?.getBooleanExtra("completed", false) ?: false
            val photosTaken = data?.getIntExtra("photos_taken", 0) ?: 0

            if (achievementId != -1 && completed) {
                // Find and update the achievement
                val currentAchievements = achievementAdapter.getCurrentAchievements()
                val updatedAchievements = currentAchievements.map { achievement ->
                    if (achievement.id == achievementId) {
                        achievement.copy(
                            isCompleted = true,
                            currentCount = photosTaken
                        )
                    } else {
                        achievement
                    }
                }

                achievementAdapter.updateAchievements(updatedAchievements)

                Toast.makeText(
                    this,
                    "Achievement completed! $photosTaken photo(s) taken.",
                    Toast.LENGTH_LONG
                ).show()
            }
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

    // Add this extension function to AchievementAdapter to get current achievements
    fun AchievementAdapter.getCurrentAchievements(): List<Achievement> {
        // This assumes you have access to the achievements list
        // You might need to make achievements public or add a getter method
        return this@AchievementListActivity.getPrivateAchievements()
    }

    private fun getPrivateAchievements(): List<Achievement> {
        // This is a workaround - in a real app, you'd make achievements accessible
        // or use a ViewModel to manage the data
        return emptyList()
    }
}

// Add this extension function to AchievementAdapter class
fun AchievementAdapter.getCurrentAchievementsList(): List<Achievement> {
    val field = this::class.java.getDeclaredField("achievements")
    field.isAccessible = true
    return field.get(this) as List<Achievement>
}