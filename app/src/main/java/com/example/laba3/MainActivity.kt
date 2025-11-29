package com.example.laba3

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import com.example.laba3.notifications.NotificationUtils
import com.example.laba3.ui.main.MainScreen

class MainActivity : ComponentActivity() {

    companion object {
        private const val REQ_POST_NOTIF = 1234
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // create notification channel (safe to call many times)
        NotificationUtils.createNotificationChannelIfNeeded(this)

        // request POST_NOTIFICATIONS on Android 13+ (optional: check first)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQ_POST_NOTIF)
            }
        }

        setContent {
            MainScreen(application)
        }
    }
}
