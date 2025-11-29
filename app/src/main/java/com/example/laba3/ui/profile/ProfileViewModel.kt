package com.example.laba3.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laba3.data.profile.ProfileDataStore
import com.example.laba3.data.profile.UserProfile
import com.example.laba3.notifications.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val store = ProfileDataStore(app)

    val profile = store.profile.stateIn(viewModelScope, SharingStarted.Lazily, UserProfile())

    fun save(fullName: String, avatar: String, resume: String, favoriteTime: String) {
        viewModelScope.launch {
            store.saveProfile(UserProfile(fullName = fullName, avatarUri = avatar, resumeUrl = resume, favoriteTime = favoriteTime))
        }

        if (favoriteTime.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$"))) {
            val parts = favoriteTime.split(":").map { it.toInt() }
            val hour = parts[0]
            val minute = parts[1]
            AlarmScheduler.scheduleDailyAlarm(getApplication(), hour, minute, fullName)
        } else {
            AlarmScheduler.cancelAlarm(getApplication())
        }
    }
}
