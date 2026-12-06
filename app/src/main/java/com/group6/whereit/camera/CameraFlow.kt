package com.group6.whereit.camera

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.group6.whereit.ItemCreationScreen
import java.io.File

/**
    Camera feature entry point: take photo or video -> fill in item details -> save.
    onItemSaved is where the database (SpotItem repository) plugs in.
 */
@Composable
fun CameraFlow(
    // Callback passed from the parent to persist the new item in the database
    onItemSaved: (
        mediaPath: String,
        isVideo: Boolean,
        description: String,
        dueDate: Long?,
        locationName: String?,
        latitude: Double?,
        longitude: Double?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    // Grab the current Android Context so we can display Toast notifications
    val context = LocalContext.current
    // Hold the file path of the captured photo/video.
    // rememberSaveable ensures this survives configuration changes (like screen rotation).
    var mediaPath by rememberSaveable { mutableStateOf<String?>(null) }
    // Track whether the captured file is a video or a still image
    var isVideo by rememberSaveable { mutableStateOf(false) }

    val currentPath = mediaPath
    //mediaPath is a simple state switch to go between CameraScreen and ItemCreationScreen
    if (currentPath == null) {
        CameraScreen(
            onMediaCaptured = { path, video ->
                // Save the file path and media type, triggering the else statement
                mediaPath = path
                isVideo = video
            },
            modifier = modifier
        )
    } else {
        ItemCreationScreen(
            mediaPath = currentPath,
            isVideo = isVideo,
            onSave = { description, dueDate, locationName, latitude, longitude ->
                // MainActivity saves the item to the database and switches to the item library
                onItemSaved(
                    currentPath,
                    isVideo,
                    description,
                    dueDate,
                    locationName,
                    latitude,
                    longitude
                )
                Toast.makeText(context, "Item saved", Toast.LENGTH_SHORT).show()
                mediaPath = null            // reset so the camera starts fresh next time
                isVideo = false
            },
            onRetake = {
                File(currentPath).delete()  // throw away the unused photo
                mediaPath = null
                isVideo = false
            },
            modifier = modifier
        )
    }
}

