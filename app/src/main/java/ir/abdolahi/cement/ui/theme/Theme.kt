package ir.abdolahi.cement.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CementBrown = Color(0xFF4B3A2A)
private val CementGold = Color(0xFFC89B3C)
private val CementSurface = Color(0xFFFFFBF7)

private val LightColors = lightColorScheme(
    primary = CementBrown,
    secondary = CementGold,
    background = CementSurface,
    surface = Color.White,
    onPrimary = Color.White
)

private val DarkColors = darkColorScheme(
    primary = CementGold,
    secondary = CementBrown
)

@Composable
fun AbdolahiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
