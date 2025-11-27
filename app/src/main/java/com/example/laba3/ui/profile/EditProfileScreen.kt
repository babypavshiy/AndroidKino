package com.example.laba3.ui.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.example.laba3.R



@Composable
fun EditProfileScreen(
    nav: NavController,
    viewModel: ProfileViewModel
) {
    val profile by viewModel.profile.collectAsState()

    var name by remember { mutableStateOf(profile.fullName) }
    var avatar by remember { mutableStateOf(profile.avatarUri) }
    var resume by remember { mutableStateOf(profile.resumeUrl) }

    val context = LocalContext.current
    var tempFile by remember { mutableStateOf<File?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            avatar = uri.toString()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempFile?.let { file ->
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                avatar = uri.toString()
            }
        } else {
            tempFile?.delete()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val f = File.createTempFile("photo_${System.currentTimeMillis()}", ".jpg", context.cacheDir)
            f.createNewFile()
            tempFile = f
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", f)
            cameraLauncher.launch(uri)
        } else {
        }
    }

    val readImagesPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            galleryLauncher.launch("image/*")
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Редактирование профиля", style = MaterialTheme.typography.h6)
        Spacer(Modifier.height(20.dp))

        AsyncImage(
            model = if (avatar.isEmpty()) R.drawable.default_avatar else avatar,
            contentDescription = null,
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .clickable {
                    val readPerm = if (android.os.Build.VERSION.SDK_INT >= 33) {
                        android.Manifest.permission.READ_MEDIA_IMAGES
                    } else {
                        android.Manifest.permission.READ_EXTERNAL_STORAGE
                    }
                    if (ContextCompat.checkSelfPermission(context, readPerm) == PackageManager.PERMISSION_GRANTED) {
                        galleryLauncher.launch("image/*")
                    } else {
                        readImagesPermissionLauncher.launch(readPerm)
                    }
                },
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = {
                val readPerm = if (android.os.Build.VERSION.SDK_INT >= 33) {
                    android.Manifest.permission.READ_MEDIA_IMAGES
                } else {
                    android.Manifest.permission.READ_EXTERNAL_STORAGE
                }
                if (ContextCompat.checkSelfPermission(context, readPerm) == PackageManager.PERMISSION_GRANTED) {
                    galleryLauncher.launch("image/*")
                } else {
                    readImagesPermissionLauncher.launch(readPerm)
                }
            }) {
                Icon(Icons.Outlined.Photo, contentDescription = "Галерея")
            }

            Spacer(Modifier.width(20.dp))

            IconButton(onClick = {
                val cameraPerm = android.Manifest.permission.CAMERA
                if (ContextCompat.checkSelfPermission(context, cameraPerm) == PackageManager.PERMISSION_GRANTED) {
                    try {
                        val f = File.createTempFile("photo_${System.currentTimeMillis()}", ".jpg", context.cacheDir)
                        f.createNewFile()
                        tempFile = f
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", f)
                        cameraLauncher.launch(uri)
                    } catch (t: Throwable) {
                        t.printStackTrace()
                    }
                } else {
                    cameraPermissionLauncher.launch(cameraPerm)
                }
            }) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = "Камера")
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("ФИО") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = resume,
            onValueChange = { resume = it },
            label = { Text("Ссылка на резюме") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(25.dp))

        Button(
            onClick = {
                viewModel.save(name, avatar, resume)
                nav.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Готово")
        }
    }
}

