package com.medipredict.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.medipredict.R
import com.medipredict.databinding.ActivitySplashBinding

/**
 * SplashActivity — shown on app launch for 2.5 seconds before navigating to MainActivity.
 * Applies a fade-in animation to the logo group.
 */
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate the logo group in
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        binding.logoGroup.startAnimation(fadeIn)

        // Delay then go to home
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, SPLASH_DELAY)
    }

    companion object {
        private const val SPLASH_DELAY = 2500L
    }
}
