package org.example.project

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import org.example.project.data.LocalMusicLoader
import org.example.project.ui.screens.App
import org.example.project.viewmodel.MusicPlayerViewModel

class MainActivity : ComponentActivity() {

    // ViewModel survives recomposition and configuration changes
    private val viewModel: MusicPlayerViewModel by viewModels()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            // Permission granted — scan MediaStore and push tracks into ViewModel
            val tracks = LocalMusicLoader.loadAllTracks()
            viewModel.setPlaylist(tracks)
        }
        // If denied, library stays empty and EmptyLibraryState is shown in UI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Initialize LocalMusicLoader with application context before any scan
        LocalMusicLoader.init(this)

        setContent {
            App()
        }

        // Request appropriate permission based on API level
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        permissionLauncher.launch(permission)
    }
}