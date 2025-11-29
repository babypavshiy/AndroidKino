package com.example.laba3.ui.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laba3.ui.main.Screen
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.shape.CircleShape
import com.example.laba3.R


@Composable
fun ProfileScreen(nav: NavController, viewModel: ProfileViewModel) {
    val profile by viewModel.profile.collectAsState()
    val ctx = LocalContext.current

    Box(Modifier.fillMaxSize()) {
        IconButton(
            onClick = { nav.navigate(Screen.EditProfile.route) },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = "Edit")
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            AsyncImage(
                model = if (profile.avatarUri.isEmpty()) R.drawable.default_avatar else profile.avatarUri,
                contentDescription = null,
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = if (profile.fullName.isEmpty()) "Без имени" else profile.fullName,
                style = MaterialTheme.typography.h6
            )

            Spacer(Modifier.height(8.dp))

            Button(onClick = {
                if (profile.resumeUrl.isNotEmpty()) {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = Uri.parse(profile.resumeUrl)
                    }
                    ctx.startActivity(intent)
                }
            }) {
                Text("Резюме")
            }
        }
    }
}

