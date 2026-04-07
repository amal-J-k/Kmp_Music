package org.example.project.ui.screens

import androidx.compose.runtime.Composable

@Composable
actual fun DesktopFolderPicker(onDirectorySelected: (String) -> Unit) {
    // No-op for iOS as we don't have a simple folder picker like desktop here
}