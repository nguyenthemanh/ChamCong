package app.chamcong.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chamcong.data.MonthKey
import app.chamcong.data.SheetLabels
import app.chamcong.ui.theme.AccentRed
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.themedDialogContainerColor
import app.chamcong.ui.theme.themedDialogShape

@Composable
fun DeleteMonthDialog(
    month: MonthKey,
    sheet: SheetLabels,
    title: String,
    body: String,
    confirm: String,
    cancel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val theme = LocalUiTheme.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themedDialogContainerColor(),
        shape = themedDialogShape(),
        tonalElevation = if (theme.layout.glass) 0.dp else 6.dp,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(body.format(sheet.monthLabel(month))) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = AccentRed, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancel)
            }
        },
    )
}
