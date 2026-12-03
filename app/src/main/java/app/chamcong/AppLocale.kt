package app.chamcong

import android.app.LocaleManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import app.chamcong.data.AppLanguage
import app.chamcong.ui.theme.AppUiStyle

/**
 * Syncs Android resources + home-screen label/icon with in-app UI language + theme.
 * Launcher uses activity-aliases (reliable on Samsung).
 */
object AppLocale {
    private const val PREFS = "app_locale"
    private const val KEY_TAG = "tag"
    private const val KEY_STYLE = "ui_style"

    private data class LauncherAlias(
        val language: AppLanguage,
        val style: AppUiStyle,
        val className: String,
    )

    private val aliases: List<LauncherAlias> = buildList {
        AppLanguage.entries.forEach { lang ->
            AppUiStyle.entries.forEach { style ->
                add(
                    LauncherAlias(
                        language = lang,
                        style = style,
                        className = "app.chamcong.Launcher${aliasLang(lang)}${aliasStyle(style)}",
                    ),
                )
            }
        }
    }

    private fun aliasLang(language: AppLanguage): String = when (language) {
        AppLanguage.VI -> "Vi"
        AppLanguage.JA -> "Ja"
        AppLanguage.KO -> "Ko"
        AppLanguage.ZH_TW -> "ZhTw"
        AppLanguage.EN -> "En"
    }

    private fun aliasStyle(style: AppUiStyle): String = when (style) {
        AppUiStyle.DEFAULT -> "Default"
        AppUiStyle.SHEET -> "Sheet"
        AppUiStyle.IOS -> "Ios"
        AppUiStyle.ONE_UI -> "OneUi"
        AppUiStyle.HARMONY -> "Harmony"
        AppUiStyle.MINIMAL -> "Minimal"
    }

    fun iconResName(style: AppUiStyle): String = when (style) {
        AppUiStyle.DEFAULT -> "ic_launcher_default"
        AppUiStyle.SHEET -> "ic_launcher_sheet"
        AppUiStyle.IOS -> "ic_launcher_ios"
        AppUiStyle.ONE_UI -> "ic_launcher_one_ui"
        AppUiStyle.HARMONY -> "ic_launcher_harmony"
        AppUiStyle.MINIMAL -> "ic_launcher_minimal"
    }

    fun tagOf(language: AppLanguage): String = when (language) {
        AppLanguage.VI -> "vi"
        AppLanguage.JA -> "ja"
        AppLanguage.KO -> "ko"
        AppLanguage.ZH_TW -> "zh-TW"
        AppLanguage.EN -> "en"
    }

    fun languageFromTag(tag: String?): AppLanguage? {
        if (tag.isNullOrBlank()) return null
        val t = tag.split(',').first().trim().lowercase()
        return when {
            t.startsWith("ja") -> AppLanguage.JA
            t.startsWith("ko") -> AppLanguage.KO
            t.startsWith("en") -> AppLanguage.EN
            t.startsWith("zh") -> AppLanguage.ZH_TW
            t.startsWith("vi") -> AppLanguage.VI
            else -> null
        }
    }

    fun apply(
        context: Context,
        language: AppLanguage,
        uiStyle: AppUiStyle = AppUiStyle.DEFAULT,
    ) {
        val app = context.applicationContext
        val tag = tagOf(language)
        app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TAG, tag)
            .putString(KEY_STYLE, uiStyle.id)
            .apply()

        applyResourceLocales(app, tag)
        applyLauncherAlias(app, language, uiStyle)
    }

    /** Restore persisted locale + icon early in Application.onCreate. */
    fun restore(context: Context) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_TAG, null)
        val fromAppCompat = languageFromTag(AppCompatDelegate.getApplicationLocales().toLanguageTags())
        val language = languageFromTag(saved) ?: fromAppCompat ?: AppLanguage.VI
        val style = AppUiStyle.fromId(prefs.getString(KEY_STYLE, null))
        apply(app, language, style)
    }

    private fun applyResourceLocales(context: Context, tag: String) {
        val current = normalize(AppCompatDelegate.getApplicationLocales().toLanguageTags())
        if (current != normalize(tag)) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }
        if (Build.VERSION.SDK_INT >= 33) {
            val lm = context.getSystemService(LocaleManager::class.java) ?: return
            val existing = normalize(lm.applicationLocales.toLanguageTags())
            if (existing != normalize(tag)) {
                lm.applicationLocales = LocaleList.forLanguageTags(tag)
            }
        }
    }

    private fun applyLauncherAlias(
        context: Context,
        language: AppLanguage,
        uiStyle: AppUiStyle,
    ) {
        val pm = context.packageManager
        aliases.forEach { alias ->
            val enabled = alias.language == language && alias.style == uiStyle
            val state = if (enabled) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            runCatching {
                pm.setComponentEnabledSetting(
                    ComponentName(context, alias.className),
                    state,
                    PackageManager.DONT_KILL_APP,
                )
            }
        }
    }

    private fun normalize(tags: String): String {
        val primary = tags.split(',').firstOrNull()?.trim().orEmpty()
        if (primary.isEmpty()) return ""
        return when {
            primary.startsWith("zh", ignoreCase = true) -> "zh-tw"
            else -> primary.substringBefore('-').lowercase()
        }
    }
}
