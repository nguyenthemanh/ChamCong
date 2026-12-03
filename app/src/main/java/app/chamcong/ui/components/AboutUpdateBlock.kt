package app.chamcong.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chamcong.BuildConfig
import app.chamcong.ui.i18n.AppStrings
import app.chamcong.ui.theme.AccentGreen
import app.chamcong.ui.theme.SheetMuted

/** Version and author (no in-app update check). */
@Composable
fun AboutUpdateBlock(strings: AppStrings) {
    val context = LocalContext.current

    Text(strings.sectionAbout, style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
    Text(
        text = strings.aboutVersion.format(BuildConfig.VERSION_NAME),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(bottom = 12.dp),
    )

    Text(strings.sectionAuthor, style = MaterialTheme.typography.titleMedium)
    Text(
        text = BuildConfig.AUTHOR_NAME,
        style = MaterialTheme.typography.titleLarge,
        color = AccentGreen,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(top = 4.dp, bottom = 8.dp)
            .clickable {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.AUTHOR_URL)),
                    )
                }
            },
    )
    Text(
        text = strings.authorRole,
        style = MaterialTheme.typography.labelLarge,
        color = SheetMuted,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}
