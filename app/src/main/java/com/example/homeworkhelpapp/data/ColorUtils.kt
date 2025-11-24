package com.example.homeworkhelpapp

import androidx.compose.ui.graphics.Color

// Light / pastel colors (good for card backgrounds)
fun colorFromName(name: String): Color {
    return when (name.lowercase()) {
        "red" -> Color(0xFFFFCDD2)      // light red
        "orange" -> Color(0xFFFFE0B2)   // light orange
        "yellow" -> Color(0xFFFFF9C4)   // light yellow
        "green" -> Color(0xFFC8E6C9)    // light green
        "blue" -> Color(0xFFBBDEFB)     // light blue
        "purple" -> Color(0xFFE1BEE7)   // light purple
        "pink" -> Color(0xFFF8BBD0)     // light pink
        "gray" -> Color(0xFFE0E0E0)     // light gray
        else -> Color(0xFFFFFFFF)       // white fallback
    }
}

// Darker / richer colors (good for dots, icons, accents)
fun darkColorFromName(name: String): Color {
    return when (name.lowercase()) {
        "red" -> Color(0xFFE53935)      // darker red
        "orange" -> Color(0xFFFB8C00)   // darker orange
        "yellow" -> Color(0xFFFBC02D)   // darker yellow
        "green" -> Color(0xFF43A047)    // darker green
        "blue" -> Color(0xFF1E88E5)     // darker blue
        "purple" -> Color(0xFF8E24AA)   // darker purple
        "pink" -> Color(0xFFD81B60)     // darker pink
        "gray" -> Color(0xFF757575)     // darker gray
        else -> Color(0xFF424242)       // dark neutral fallback
    }
}
