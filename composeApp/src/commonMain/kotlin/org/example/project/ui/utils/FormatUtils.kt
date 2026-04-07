package org.example.project.ui.utils


/**
 * Formats a duration in milliseconds to a human-readable mm:ss string.
 * Example: 213000ms -> "3:33"
 */
fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}