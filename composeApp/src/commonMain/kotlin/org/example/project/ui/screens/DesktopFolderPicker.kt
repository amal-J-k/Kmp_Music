package org.example.project.ui.screens

import androidx.compose.runtime.Composable

@Composable
expect fun DesktopFolderPicker(onDirectorySelected: (String) -> Unit)
