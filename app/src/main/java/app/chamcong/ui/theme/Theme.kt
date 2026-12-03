package app.chamcong.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun ChamCongTheme(
    style: AppUiStyle = AppUiStyle.DEFAULT,
    content: @Composable () -> Unit,
) {
    val tokens = UiThemes.of(style)
    CompositionLocalProvider(LocalUiTheme provides tokens) {
        MaterialTheme(
            colorScheme = tokens.colorScheme(),
            typography = ChamCongTypography,
            content = content,
        )
    }
}
