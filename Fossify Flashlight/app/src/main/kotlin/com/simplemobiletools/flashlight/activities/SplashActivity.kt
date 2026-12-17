package com.simplemobiletools.flashlight.activities

import android.content.Context
import com.simplemobiletools.flashlight.helpers.applyMinFontScale

import android.content.Intent
import org.fossify.commons.activities.BaseSplashActivity

class SplashActivity : BaseSplashActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.applyMinFontScale())
    }

    override fun initActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
