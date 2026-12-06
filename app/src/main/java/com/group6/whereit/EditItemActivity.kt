package com.group6.whereit

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.group6.whereit.data.SpotItem
import com.group6.whereit.data.SpotRepository
import com.group6.whereit.data.WhereItDatabase
import com.group6.whereit.ui.WhereItTheme
import android.content.res.Configuration
import kotlinx.coroutines.launch
import androidx.activity.enableEdgeToEdge

class EditItemActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Room database and repository
        val db = WhereItDatabase.getInstance(this)
        val repository = SpotRepository(db.spotItemDao())

        // Same pattern as lab2: read the ID from the Intent
        val itemId = intent.getLongExtra("item_id", -1L)

        // Use the same dark/light choice as the main screen's toggle
        val prefs = getSharedPreferences("whereit_prefs", MODE_PRIVATE)
        val systemDark = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val darkMode = prefs.getBoolean("dark_mode", systemDark)

        enableEdgeToEdge()

        setContent {
            var item by remember { mutableStateOf<SpotItem?>(null) }

            // Fetch the item from Room when the Activity opens
            LaunchedEffect(itemId) {
                if (itemId != -1L) {
                    item = repository.getById(itemId)
                }
            }

            // Render once the item finishes loading from the database
            val loadedItem = item
            if (loadedItem != null) WhereItTheme(darkTheme = darkMode) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ItemCreationScreen(
                        mediaPath = loadedItem.photoPath,
                        isVideo = loadedItem.isVideo,
                        initialDescription = loadedItem.description,
                        initialDueDate = loadedItem.dueDate, // or loadedItem.dueDateMillis
                        initialLocation = loadedItem.locationName,
                        initialLatitude = loadedItem.latitude,
                        initialLongitude = loadedItem.longitude,
                        isEditing = true,
                        onSave = {
                            updatedDescription,
                            updatedDueDate,
                            updatedLocation,
                            updatedLat,
                            // Persist updated fields in a coroutine, notify user, and close Activity
                            updatedLon -> lifecycleScope.launch {
                                repository.update(
                                    loadedItem.copy(
                                        description = updatedDescription,
                                        dueDate = updatedDueDate,
                                        locationName = updatedLocation,
                                        latitude = updatedLat,
                                        longitude = updatedLon
                                    )
                                )
                                Toast.makeText(
                                    this@EditItemActivity,
                                    "Saved: $updatedDescription",
                                    Toast.LENGTH_SHORT
                                ).show()
                                finish()
                            }
                        },
                        onRetake = {
                            // Acts as the Back/Cancel button in edit mode
                            finish()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
