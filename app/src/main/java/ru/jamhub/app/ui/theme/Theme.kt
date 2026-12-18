package ru.jamhub.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryOrange = Color(0xFFC96A00)
val PrimaryDark = Color(0xFFA85700)
val SplashBrown = Color(0xFF6D3B0E)
val SplashBeige = Color(0xFFF5E6CC)
val BgCream = Color(0xFFFDF6EC)
val CardWhite = Color(0xFFFFFFFF)
val BorderWarm = Color(0xFFEFE2CF)
val TextDark = Color(0xFF1F2937)
val TextMuted = Color(0xFF6B7280)
val MatchBg = Color(0xFFFEF3C7)
val MatchText = Color(0xFFB45309)
val OnlineGreen = Color(0xFF15803D)
val BadgeRed = Color(0xFFDC2626)

private val JamHubColorScheme = lightColorScheme(
    primary = PrimaryOrange,
    onPrimary = Color.White,
    background = BgCream,
    onBackground = TextDark,
    surface = CardWhite,
    onSurface = TextDark,
    outline = BorderWarm
)

@Composable
fun JamHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JamHubColorScheme,
        content = content
    )
}
