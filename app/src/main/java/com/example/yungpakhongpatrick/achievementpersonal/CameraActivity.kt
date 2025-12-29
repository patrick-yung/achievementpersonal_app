package com.example.yungpakhongpatrick.achievementpersonal.com.example.yungpakhongpatrick.achievementpersonal

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.yungpakhongpatrick.achievementpersonal.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraActivity : AppCompatActivity() {

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
        private const val CAMERA_REQUEST_CODE = 101
        const val EXTRA_ACHIEVEMENT_ID = "extra_achievement_id"
        const val EXTRA_ACHIEVEMENT_TITLE = "extra_achievement_title"
        const val EXTRA_REQUIRED_COUNT = "extra_required_count"

        private var imageUri: Uri? = null
    }

    private lateinit var cameraButton: Button
    private lateinit var previewImageView: ImageView
    private lateinit var confirmButton: Button
    private lateinit var cancelButton: Button

    private var achievementId: Int = -1
    private var achievementTitle: String = ""
    private var requiredCount: Int = 1
    private var photosTaken: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        // Get data from intent
        achievementId = intent.getIntExtra(EXTRA_ACHIEVEMENT_ID, -1)
        achievementTitle = intent.getStringExtra(EXTRA_ACHIEVEMENT_TITLE) ?: ""
        requiredCount = intent.getIntExtra(EXTRA_REQUIRED_COUNT, 1)

        // Initialize views
        cameraButton = findViewById(R.id.btn_open_camera)
        previewImageView = findViewById(R.id.image_preview)
        confirmButton = findViewById(R.id.btn_confirm)
        cancelButton = findViewById(R.id.btn_cancel)

        cameraButton.setOnClickListener {
            if (checkCameraPermission()) {
                openCamera()
            } else {
                requestCameraPermission()
            }
        }

        confirmButton.setOnClickListener {
            if (photosTaken >= requiredCount) {
                val resultIntent = Intent()
                resultIntent.putExtra("achievement_id", achievementId)
                resultIntent.putExtra("completed", true)
                resultIntent.putExtra("photos_taken", photosTaken)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Need to take $requiredCount photos. You've taken $photosTaken",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        cancelButton.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }

    private fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_REQUEST_CODE
        )
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        // Create a file to save the image
        imageUri = createImageUri()
        imageUri?.let {
            intent.putExtra(MediaStore.EXTRA_OUTPUT, it)
        }

        startActivityForResult(intent, CAMERA_REQUEST_CODE)
    }

    private fun createImageUri(): Uri? {
        val contentValues = ContentValues().apply {
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            put(MediaStore.Images.Media.DISPLAY_NAME, "achievement_${achievementId}_$timeStamp.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AchievementApp")
            }
        }

        return contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CAMERA_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera()
                } else {
                    Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            CAMERA_REQUEST_CODE -> {
                if (resultCode == Activity.RESULT_OK) {
                    photosTaken++
                    imageUri?.let { uri ->
                        previewImageView.setImageURI(uri)
                        previewImageView.visibility = ImageView.VISIBLE

                        // Update UI
                        cameraButton.text = "Take Photo ($photosTaken/$requiredCount)"

                        if (photosTaken >= requiredCount) {
                            cameraButton.isEnabled = false
                            Toast.makeText(
                                this,
                                "Photo requirement met! Tap Confirm to complete achievement.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }
}