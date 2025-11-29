package com.example.laba3.ui.profile

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.laba3.notifications.NotificationUtils
import java.io.File
import java.util.Calendar
import androidx.compose.ui.draw.clip

@Composable
fun EditProfileScreen(
    nav: NavController,
    viewModel: ProfileViewModel
) {
    val profile by viewModel.profile.collectAsState()
    var name by remember { mutableStateOf(profile.fullName) }
    var avatar by remember { mutableStateOf(profile.avatarUri) }
    var resume by remember { mutableStateOf(profile.resumeUrl) }
    var favoriteTime by remember { mutableStateOf(profile.favoriteTime) }

    val context = LocalContext.current
    var tempFile by remember { mutableStateOf<File?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { avatar = it.toString() }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            tempFile?.let { f ->
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", f)
                avatar = uri.toString()
            }
        } else {
            tempFile?.delete()
            tempFile = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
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
            // else
        }
    }

    val readImagesPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) galleryLauncher.launch("image/*")
    }

    val timePicker = remember {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, hour, minute ->
                favoriteTime = String.format("%02d:%02d", hour, minute)
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        )
    }

    val timeValid by remember(favoriteTime) {
        derivedStateOf {
            favoriteTime.isEmpty() ||
                    favoriteTime.matches(Regex("^([01]\\d|2[0-3]):[0-5]\\d$"))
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
            model = if (avatar.isEmpty()) null else avatar,
            contentDescription = null,
            modifier = Modifier
                .size(130.dp)
                .clip(CircleShape)
                .clickable {
                    val readPerm = if (android.os.Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
                    else Manifest.permission.READ_EXTERNAL_STORAGE

                    if (ContextCompat.checkSelfPermission(context, readPerm) == PackageManager.PERMISSION_GRANTED) {
                        galleryLauncher.launch("image/*")
                    } else {
                        readImagesPermissionLauncher.launch(readPerm)
                    }
                },
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = {
                val readPerm = if (android.os.Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
                else Manifest.permission.READ_EXTERNAL_STORAGE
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
                val cameraPerm = Manifest.permission.CAMERA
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
                } else cameraPermissionLauncher.launch(cameraPerm)
            }) {
                Icon(Icons.Outlined.CameraAlt, contentDescription = "Камера")
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ФИО") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = resume, onValueChange = { resume = it }, label = { Text("Ссылка на резюме") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = favoriteTime,
            onValueChange = { favoriteTime = it },
            label = { Text("Время любимой пары (HH:mm)") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = { timePicker.show() }) {
                    Icon(Icons.Outlined.Photo, contentDescription = "Выбрать время")
                }
            },
            isError = !timeValid
        )

        if (!timeValid) {
            Text("Неверный формат времени (должен быть HH:mm)", color = MaterialTheme.colors.error)
        }

        Spacer(Modifier.height(25.dp))

        Button(onClick = {
            NotificationUtils.createNotificationChannelIfNeeded(context)
            viewModel.save(name, avatar, resume, favoriteTime)
            nav.popBackStack()
        }, enabled = timeValid, modifier = Modifier.fillMaxWidth()) {
            Text("Готово")
        }
    }
}
