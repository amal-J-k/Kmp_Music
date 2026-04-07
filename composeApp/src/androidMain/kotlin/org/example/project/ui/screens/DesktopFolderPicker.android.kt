package org.example.project.ui.screens

import androidx.compose.runtime.Composable

@Composable
actual fun DesktopFolderPicker(onDirectorySelected: (String) -> Unit) {
    // No-op on Android as we use MediaStore to scan music automatically
}