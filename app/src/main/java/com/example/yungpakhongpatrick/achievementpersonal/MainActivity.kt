package com.example.yungpakhongpatrick.achievementpersonal

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.yungpakhongpatrick.achievementpersonal.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    // Declare a variable for the View Binding object
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inflate the layout and set up View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Use a Handler to delay the animation for a smoother entrance effect
        Handler(Looper.getMainLooper()).postDelayed({
            // Make the buttons visible
            binding.btnGetStarted.visibility = View.VISIBLE
            binding.tvLogin.visibility = View.VISIBLE

            // Load and start the animation
            val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
            binding.btnGetStarted.startAnimation(slideUp)
            binding.tvLogin.startAnimation(slideUp)
        }, 500) // Delay of 500 milliseconds

        // Set up the click listener for the "Get Started" button
        binding.btnGetStarted.setOnClickListener {
            // Create an Intent to start the LoginActivity
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }

    }
}
