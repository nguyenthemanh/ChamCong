package app.chamcong

import android.content.Context
import app.chamcong.data.AppLanguage

/**
 * One-shot "what's new" after an upgrade (not on fresh install).
 * Persist [PREF_LAST_SEEN] so the dialog never repeats for the same build.
 */
object WhatsNew {
    private const val PREFS = "whats_new"
    private const val PREF_LAST_SEEN = "last_seen_version_code"

    data class Pending(
        val versionName: String,
        val bullets: List<String>,
    )

    /**
     * @return release notes to show once, or null if nothing to show.
     * Always advances the stored marker for fresh installs / same version.
     */
    fun consumeIfUpgraded(context: Context, language: AppLanguage): Pending? {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastSeen = prefs.getInt(PREF_LAST_SEEN, 0)
        val current = BuildConfig.VERSION_CODE
        if (lastSeen <= 0 || lastSeen >= current) {
            if (lastSeen != current) {
                prefs.edit().putInt(PREF_LAST_SEEN, current).apply()
            }
            return null
        }
        val bullets = notesBetween(lastSeen, current, language)
        if (bullets.isEmpty()) {
            prefs.edit().putInt(PREF_LAST_SEEN, current).apply()
            return null
        }
        return Pending(versionName = BuildConfig.VERSION_NAME, bullets = bullets)
    }

    fun markSeen(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(PREF_LAST_SEEN, BuildConfig.VERSION_CODE)
            .apply()
    }

    private fun notesBetween(fromExclusive: Int, toInclusive: Int, language: AppLanguage): List<String> {
        val out = mutableListOf<String>()
        for (code in (fromExclusive + 1)..toInclusive) {
            out += notesFor(code, language)
        }
        return out
    }

    private fun notesFor(versionCode: Int, language: AppLanguage): List<String> = when (versionCode) {
        8 -> when (language) {
            AppLanguage.VI -> listOf(
                "6 giao diện: Mặc định, Giấy bảng, Liquid Glass, One UI, Harmony, Tối giản.",
                "Liquid Glass bóng kiểu iOS 27 — áp dụng toàn app và Cài đặt.",
                "Bố cục bảng khác nhau theo giao diện; in/xuất PDF·JPG vẫn đầy đủ như gốc.",
                "Toolbar công trường có nhãn + Vị trí hiện tại theo vùng bảng.",
                "Giờ tăng ca mặc định tắt; bật lại trong Cài đặt khi cần.",
            )
            AppLanguage.JA -> listOf(
                "6つのUI：標準・帳票紙・Liquid Glass・One UI・Harmony・ミニマル。",
                "Liquid Glass（iOS 27風）をアプリ全体と設定に適用。",
                "表レイアウトはUIごとに変化。印刷PDF・JPGは従来どおり完全。",
                "現場ツールバーにラベル＋現在地（帳票の地域言語）。",
                "残業は初期オフ。必要なら設定でオン。",
            )
            AppLanguage.KO -> listOf(
                "UI 6종: 기본, 시트, Liquid Glass, One UI, Harmony, 미니멀.",
                "Liquid Glass(iOS 27 스타일)를 앱·설정 전체에 적용.",
                "표 레이아웃은 UI마다 다름. PDF·JPG 출력은 기존처럼 완전.",
                "현장 도구모음 라벨 + 현재 위치(시트 지역 언어).",
                "잔업은 기본 꺼짐. 필요하면 설정에서 켜세요.",
            )
            AppLanguage.ZH_TW -> listOf(
                "六種介面：預設、表單紙、Liquid Glass、One UI、Harmony、極簡。",
                "Liquid Glass（iOS 27 風格）套用至整個 App 與設定。",
                "表格版面依介面而異；PDF·JPG 列印仍完整如舊。",
                "工地工具列含說明＋目前位置（依表單地區語言）。",
                "加班預設關閉；需要時可在設定中開啟。",
            )
            AppLanguage.EN -> listOf(
                "6 UIs: Default, Sheet, Liquid Glass, One UI, Harmony, Minimal.",
                "Liquid Glass (iOS 27–style) across the app and Settings.",
                "Table layout differs per UI; PDF/JPG export stays fully complete.",
                "Site toolbar keeps labels + Current location (sheet-region language).",
                "Overtime is off by default; turn it on in Settings when needed.",
            )
        }
        else -> emptyList()
    }
}
