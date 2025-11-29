package com.example.laba3.data.profile

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.profileDataStore by preferencesDataStore("profile_prefs")

data class UserProfile(
    val fullName: String = "",
    val avatarUri: String = "",
    val resumeUrl: String = "",
    val favoriteTime: String = ""
)

class ProfileDataStore(private val context: Context) {

    companion object {
        val FULL_NAME = stringPreferencesKey("full_name")
        val AVATAR = stringPreferencesKey("avatar_uri")
        val RESUME = stringPreferencesKey("resume_url")
        val FAVORITE_TIME = stringPreferencesKey("favorite_time")
    }

    val profile: Flow<UserProfile> =
        context.profileDataStore.data.map { prefs ->
            UserProfile(
                fullName = prefs[FULL_NAME] ?: "",
                avatarUri = prefs[AVATAR] ?: "",
                resumeUrl = prefs[RESUME] ?: "",
                favoriteTime = prefs[FAVORITE_TIME] ?: ""
            )
        }

    suspend fun saveProfile(user: UserProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[FULL_NAME] = user.fullName
            prefs[AVATAR] = user.avatarUri
            prefs[RESUME] = user.resumeUrl
            prefs[FAVORITE_TIME] = user.favoriteTime
        }
    }
}
