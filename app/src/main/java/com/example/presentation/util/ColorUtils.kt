package com.example.presentation.util

import androidx.compose.ui.graphics.Color

/**
 * Utility function to map Tailwind CSS utility classes to Compose Color objects.
 */
fun parseTailwindColor(colorStr: String): Color {
    return when (colorStr) {
        "bg-emerald-500" -> Color(0xFF10B981)
        "bg-rose-500" -> Color(0xFFF43F5E)
        "bg-blue-500" -> Color(0xFF3B82F6)
        "bg-amber-500" -> Color(0xFFF59E0B)
        "bg-purple-500" -> Color(0xFF8B5CF6)
        "bg-teal-500" -> Color(0xFF14B8A6)
        else -> Color(0xFF2563EB)
    }
}
