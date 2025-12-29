package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

// Defines the structure for a category
data class AchievementCategory(
    val id: Int,
    val title: String,
    val iconResId: Int,
    val description: String,
    val totalAchievements: Int,
    val completedAchievements: Int,
    val type: CategoryType = CategoryType.BASIC
)

// An enum to define the different types of categories
enum class CategoryType {
    BASIC, DAILY, FITNESS, LEARNING, FINANCIAL, SOCIAL, PHOTO
}

// Achievement types to determine how they are completed
enum class AchievementType {
    CHECKBOX, CAMERA, LOCATION, INPUT
}

// Defines the structure for a single achievement
data class Achievement(
    val id: Int,
    val title: String,
    val description: String,
    val categoryId: Int,
    val iconResId: Int,
    var isCompleted: Boolean = false,
    val type: AchievementType = AchievementType.CHECKBOX,
    val requiredCount: Int = 1,
    var currentCount: Int = 0
)