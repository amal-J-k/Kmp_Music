package org.example.project.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
actual fun DesktopFolderPicker(onDirectorySelected: (String) -> Unit) {
    var pathInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = pathInput,
            onValueChange = { pathInput = it },
            placeholder = { Text("/home/user/Music") },
            label = { Text("Music folder path") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )
        Button(
            onClick = { if (pathInput.isNotBlank()) onDirectorySelected(pathInput.trim()) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Load Music")
        }
    }
}