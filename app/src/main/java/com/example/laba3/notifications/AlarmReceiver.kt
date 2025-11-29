package com.example.laba3.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val REQUEST_CODE = 1001
        const val EXTRA_NAME = "extra_name"
        const val CHANNEL_ID = "favorite_pair_channel"
        const val NOTIF_ID = 2001
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val name = intent?.getStringExtra(EXTRA_NAME) ?: "Началась пара"

        NotificationUtils.showNotification(
            context = context,
            channelId = CHANNEL_ID,
            title = "Время любимой пары",
            text = if (name.isNotBlank()) "$name — начинается пара!" else "Ваша пара начинается сейчас",
            notifId = NOTIF_ID
        )
    }
}
