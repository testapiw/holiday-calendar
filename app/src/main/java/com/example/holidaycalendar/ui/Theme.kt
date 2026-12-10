package com.example.holidaycalendar.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Every Material shape is a plain rectangle: no rounded corners anywhere. */
private val Square = RoundedCornerShape(0.dp)
private val SquareShapes = Shapes(
    extraSmall = Square,
    small = Square,
    medium = Square,
    large = Square,
    extraLarge = Square,
)

@Immutable
data class DayColors(
    val holiday: Color,
    val onHoliday: Color,
    val observed: Color,
    val weekendBg: Color,
    val weekendText: Color,
    val grid: Color,
    val note: Color,
)

private val LightDayColors = DayColors(
    holiday = Color(0xFFC62828),
    onHoliday = Color.White,
    observed = Color(0xFFEF6C00),
    weekendBg = Color(0xFFFFEBEE),
    weekendText = Color(0xFFC62828),
    grid = Color(0xFFBDBDBD),
    note = Color(0xFF2E7D32),
)

private val DarkDayColors = DayColors(
    holiday = Color(0xFFD32F2F),
    onHoliday = Color.White,
    observed = Color(0xFFF57C00),
    weekendBg = Color(0xFF3A2224),
    weekendText = Color(0xFFEF9A9A),
    grid = Color(0xFF424242),
    note = Color(0xFF81C784),
)

val LocalDayColors = staticCompositionLocalOf { LightDayColors }

@Composable
fun CalendarTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) {
        darkColorScheme(primary = Color(0xFF90CAF9), onPrimary = Color(0xFF0D2A45))
    } else {
        lightColorScheme(primary = Color(0xFF1565C0), onPrimary = Color.White)
    }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalDayColors provides if (dark) DarkDayColors else LightDayColors,
    ) {
        MaterialTheme(colorScheme = scheme, shapes = SquareShapes, content = content)
    }
}
