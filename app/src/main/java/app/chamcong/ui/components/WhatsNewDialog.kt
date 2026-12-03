package app.chamcong.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chamcong.ui.theme.AppUiStyle
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.liquidGlass
import app.chamcong.ui.theme.themedDialogContainerColor
import app.chamcong.ui.theme.themedDialogShape

/** Upgrade notes dialog — chrome matches the active app UI style. */
@Composable
fun WhatsNewDialog(
    title: String,
    bullets: List<String>,
    confirmLabel: String,
    onDismiss: () -> Unit,
) {
    val theme = LocalUiTheme.current
    val style = theme.style
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themedDialogContainerColor(),
        shape = themedDialogShape(),
        tonalElevation = when (style) {
            AppUiStyle.IOS -> 0.dp
            AppUiStyle.MINIMAL -> 0.dp
            else -> 6.dp
        },
        title = {
            Text(
                text = title,
                fontWeight = when (style) {
                    AppUiStyle.IOS, AppUiStyle.ONE_UI -> FontWeight.Bold
                    AppUiStyle.MINIMAL -> FontWeight.Medium
                    else -> FontWeight.SemiBold
                },
                color = theme.ink,
                style = when (style) {
                    AppUiStyle.IOS -> MaterialTheme.typography.titleLarge
                    AppUiStyle.ONE_UI -> MaterialTheme.typography.headlineSmall
                    else -> MaterialTheme.typography.titleMedium
                },
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(
                    when (style) {
                        AppUiStyle.ONE_UI -> 12.dp
                        AppUiStyle.MINIMAL -> 6.dp
                        else -> 10.dp
                    },
                ),
            ) {
                bullets.forEach { line ->
                    WhatsNewBullet(line = line, style = style)
                }
            }
        },
        confirmButton = {
            when (style) {
                AppUiStyle.IOS -> {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accent.copy(alpha = 0.92f),
                            contentColor = Color.White,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    ) {
                        Text(confirmLabel, fontWeight = FontWeight.SemiBold)
                    }
                }
                AppUiStyle.ONE_UI -> {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accent,
                            contentColor = theme.accentOn,
                        ),
                    ) {
                        Text(confirmLabel, fontWeight = FontWeight.Bold)
                    }
                }
                AppUiStyle.HARMONY -> {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.accent,
                            contentColor = theme.accentOn,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    ) {
                        Text(confirmLabel, fontWeight = FontWeight.Bold)
                    }
                }
                AppUiStyle.MINIMAL -> {
                    TextButton(onClick = onDismiss) {
                        Text(confirmLabel, color = theme.ink, fontWeight = FontWeight.Medium)
                    }
                }
                AppUiStyle.SHEET, AppUiStyle.DEFAULT -> {
                    TextButton(onClick = onDismiss) {
                        Text(confirmLabel, color = theme.accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
    )
}

@Composable
private fun WhatsNewBullet(line: String, style: AppUiStyle) {
    val theme = LocalUiTheme.current
    when (style) {
        AppUiStyle.IOS -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = RoundedCornerShape(14.dp),
                        base = Color.White.copy(alpha = 0.4f),
                        elevation = 4.dp,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("●", color = theme.accent, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                Text(line, style = MaterialTheme.typography.bodyLarge, color = theme.ink)
            }
        }
        AppUiStyle.ONE_UI -> {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(theme.surfaceAlt)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Text(line, style = MaterialTheme.typography.bodyLarge, color = theme.ink)
            }
        }
        AppUiStyle.HARMONY -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, theme.accent.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                    .background(theme.surface)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(theme.accent)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    Text("◆", color = theme.accentOn, fontSize = 9.sp)
                }
                Text(line, style = MaterialTheme.typography.bodyMedium, color = theme.ink)
            }
        }
        AppUiStyle.MINIMAL -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, theme.line)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("–", color = theme.muted)
                Text(line, style = MaterialTheme.typography.bodyMedium, color = theme.ink)
            }
        }
        AppUiStyle.SHEET -> {
            Text(
                text = "• $line",
                style = MaterialTheme.typography.bodyLarge,
                color = theme.ink,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(theme.header.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
        AppUiStyle.DEFAULT -> {
            Text(
                text = "• $line",
                style = MaterialTheme.typography.bodyLarge,
                color = theme.ink,
            )
        }
    }
}
