package io.github.prateekthakur272.paperlite.domain.model

import androidx.compose.ui.graphics.Color

/**
 * Curated light/dark note color themes ported from devspace's `note_theme.dart`.
 */
data class NoteColorTheme(
    val key: String,
    val label: String,
    val accent: Color,
    val darkSurface: Color,
    val lightSurface: Color,
) {
    fun surface(isDark: Boolean): Color = if (isDark) darkSurface else lightSurface
}

object NoteColorThemes {
    val all: List<NoteColorTheme> = listOf(
        NoteColorTheme(
            key = "purple",
            label = "Purple",
            accent = Color(0xFF8B5CF6),
            darkSurface = Color(0xFF261D3A),
            lightSurface = Color(0xFFF3E8FF)
        ),
        NoteColorTheme(
            key = "blue",
            label = "Blue",
            accent = Color(0xFF3B82F6),
            darkSurface = Color(0xFF1B283E),
            lightSurface = Color(0xFFEFF6FF)
        ),
        NoteColorTheme(
            key = "teal",
            label = "Teal",
            accent = Color(0xFF14B8A6),
            darkSurface = Color(0xFF132F2B),
            lightSurface = Color(0xFFF0FDFA)
        ),
        NoteColorTheme(
            key = "green",
            label = "Green",
            accent = Color(0xFF22C55E),
            darkSurface = Color(0xFF16321F),
            lightSurface = Color(0xFFF0FDF4)
        ),
        NoteColorTheme(
            key = "amber",
            label = "Amber",
            accent = Color(0xFFF59E0B),
            darkSurface = Color(0xFF362B17),
            lightSurface = Color(0xFFFFFBEB)
        ),
        NoteColorTheme(
            key = "coral",
            label = "Coral",
            accent = Color(0xFFF97316),
            darkSurface = Color(0xFF382317),
            lightSurface = Color(0xFFFFF7ED)
        ),
        NoteColorTheme(
            key = "rose",
            label = "Rose",
            accent = Color(0xFFF43F5E),
            darkSurface = Color(0xFF381921),
            lightSurface = Color(0xFFFFF1F2)
        ),
        NoteColorTheme(
            key = "plum",
            label = "Plum",
            accent = Color(0xFFA855F7),
            darkSurface = Color(0xFF301B3A),
            lightSurface = Color(0xFFFAF5FF)
        ),
        NoteColorTheme(
            key = "slate",
            label = "Slate",
            accent = Color(0xFF64748B),
            darkSurface = Color(0xFF242730),
            lightSurface = Color(0xFFF8FAFC)
        ),
    )

    fun byKey(key: String?): NoteColorTheme? =
        if (key.isNullOrBlank()) null else all.firstOrNull { it.key == key }
}
