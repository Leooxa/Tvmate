package com.tvmate.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Colours of the app. The theme and the accent colour can be changed in Settings,
 * so every colour is read through a getter that follows those two values.
 */
object TvTheme {

    private class Palette(
        val bgPrimary: Color,
        val bgSecondary: Color,
        val bgSidebar: Color,
        val bgRow: Color,
        val selectedBg: Color,
        val focusBg: Color,
        val divider: Color
    )

    private val palettes = listOf(
        // 0: Navy (the original look)
        Palette(
            Color(0xFF0D1117), Color(0xFF161B22), Color(0xFF0A0D12), Color(0xFF131920),
            Color(0xFF1B2838), Color(0xFF243246), Color(0xFF222A35)
        ),
        // 1: Black (pure black, good on OLED)
        Palette(
            Color(0xFF000000), Color(0xFF0C0C0E), Color(0xFF000000), Color(0xFF0A0A0C),
            Color(0xFF16181C), Color(0xFF22262C), Color(0xFF1A1C20)
        ),
        // 2: Graphite (lighter grey)
        Palette(
            Color(0xFF1E2227), Color(0xFF282D33), Color(0xFF171A1E), Color(0xFF252A30),
            Color(0xFF30363E), Color(0xFF3B434D), Color(0xFF363D46)
        )
    )

    val themeNames = listOf("Navy", "Black", "Graphite")

    /** Name, main colour. */
    val accents = listOf(
        "Blue" to Color(0xFF2F81F7),
        "Red" to Color(0xFFE5484D),
        "Green" to Color(0xFF2FB36D),
        "Purple" to Color(0xFF8E4EC6),
        "Orange" to Color(0xFFF76B15),
        "Teal" to Color(0xFF12A594),
        "Pink" to Color(0xFFD6409F),
        "Gold" to Color(0xFFE0A100)
    )

    var themeIndex by mutableIntStateOf(0)
    var accentIndex by mutableIntStateOf(0)

    private val p: Palette get() = palettes[themeIndex.coerceIn(0, palettes.lastIndex)]
    private val tint: Float get() = if (accentIndex == 0) 0f else 0.28f

    val bgPrimary: Color get() = p.bgPrimary
    val bgSecondary: Color get() = p.bgSecondary
    val bgSidebar: Color get() = p.bgSidebar
    val bgRow: Color get() = p.bgRow

    val accent: Color get() = accents[accentIndex.coerceIn(0, accents.lastIndex)].second
    val accentDim: Color get() = if (accentIndex == 0) Color(0xFF1F5FBF) else lerp(accent, Color.Black, 0.3f)
    val live = Color(0xFFE63946)

    val textPrimary = Color(0xFFF0F3F7)
    val textSecondary = Color(0xFF9AA5B4)
    val textMuted = Color(0xFF5C6773)

    val selectedBg: Color get() = lerp(p.selectedBg, accent, tint * 0.6f)
    val focusBg: Color get() = lerp(p.focusBg, accent, tint)
    val hoverBg: Color get() = p.bgSecondary

    val divider: Color get() = p.divider
    val scrim = Color(0xB3000000)
}