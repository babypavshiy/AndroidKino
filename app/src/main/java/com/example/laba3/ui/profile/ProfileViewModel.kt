package com.example.laba3.ui.profile

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.laba3.data.profile.ProfileDataStore
import com.example.laba3.data.profile.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val store = ProfileDataStore(app)

    val profile = store.profile.stateIn(
        viewModelScope,
        SharingStarted.Lazily,
        UserProfile()
    )

    fun save(fullName: String, avatar: String, resume: String) {
        viewModelScope.launch {
            store.saveProfile(
                UserProfile(
                    fullName = fullName,
                    avatarUri = avatar,
                    resumeUrl = resume
                )
            )
        }
    }
}
