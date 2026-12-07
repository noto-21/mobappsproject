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

/**
 * Activity for viewing and editing an existing saved item.
 * Loads the item from Room using the "item_id" Intent extra and reuses ItemCreationScreen in edit mode.
 */
class EditItemActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Room database and repository
        val db = WhereItDatabase.getInstance(this)
        val repository = SpotRepository(db.spotItemDao())

        // Read the target item's Room ID passed from ItemsListScreen
        val itemId = intent.getLongExtra("item_id", -1L)

        // Match the user's saved dark/light theme preference (defaulting to system setting)
        val prefs = getSharedPreferences("whereit_prefs", MODE_PRIVATE)
        val systemDark = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val darkMode = prefs.getBoolean("dark_mode", systemDark)

        // Draw content behind system bars for edge-to-edge layout
        enableEdgeToEdge()

        setContent {
            var item by remember { mutableStateOf<SpotItem?>(null) }

            // Fetch the item asynchronously from Room when the Activity opens
            LaunchedEffect(itemId) {
                if (itemId != -1L) {
                    item = repository.getById(itemId)
                }
            }

            // Render the edit form once the item finishes loading from the database
            val loadedItem = item
            if (loadedItem != null) WhereItTheme(darkTheme = darkMode) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ItemCreationScreen(
                        mediaPath = loadedItem.photoPath,
                        isVideo = loadedItem.isVideo,
                        initialDescription = loadedItem.description,
                        initialDueDate = loadedItem.dueDate,
                        initialLocation = loadedItem.locationName,
                        initialLatitude = loadedItem.latitude,
                        initialLongitude = loadedItem.longitude,
                        isEditing = true,
                        // Persist updated fields in Room, confirm via Toast, and close the Activity
                        onSave = {
                                updatedDescription,
                                updatedDueDate,
                                updatedLocation,
                                updatedLat,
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
                            // Acts as the Back/Cancel button when editing an existing item
                            finish()
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
