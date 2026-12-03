package app.chamcong.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "chamcong_v1")

class AttendanceRepository(private val context: Context) {

    private val nameKey = stringPreferencesKey("employee_name")
    private val kanaKey = stringPreferencesKey("employee_kana")
    private val salaryEnabledKey = booleanPreferencesKey("salary_enabled")
    private val overtimeEnabledKey = booleanPreferencesKey("overtime_enabled")
    private val flagEnabledKey = booleanPreferencesKey("flag_enabled")
    private val wageKey = longPreferencesKey("daily_wage")
    private val otKey = longPreferencesKey("overtime_hour")
    private val flagBonusKey = longPreferencesKey("flag_bonus")
    private val deductionKey = longPreferencesKey("monthly_deduction")
    private val flagOnKey = stringPreferencesKey("flag_label_on")
    private val flagOffKey = stringPreferencesKey("flag_label_off")
    private val monthsKey = stringPreferencesKey("known_months")
    private val languageKey = stringPreferencesKey("language")
    private val sheetLanguageKey = stringPreferencesKey("sheet_language")
    private val sheetTitleKey = stringPreferencesKey("sheet_title_custom")
    private val uiStyleKey = stringPreferencesKey("ui_style")
    private val setupDoneKey = booleanPreferencesKey("setup_done")
    private val dataRevisionKey = longPreferencesKey("data_revision")
    private val cloudUidKey = stringPreferencesKey("cloud_uid")
    /** JSON object: "yyyy-M" → last local edit millis (for cloud merge). */
    private val monthTsKey = stringPreferencesKey("month_updated_at")

    /** False until first-run setup form is completed. */
    val setupDone: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[setupDoneKey] ?: false
    }

    val settings: Flow<PaySettings> = context.dataStore.data.map { prefs ->
        val defaults = PaySettings()
        // Pre-1.0.1: salary/flag defaulted ON and keys may be absent. After setup_done,
        // missing keys keep legacy true; fresh installs (no setup) use PaySettings defaults.
        val setupDone = prefs[setupDoneKey] ?: false
        val legacyFeatureOn = true
        PaySettings(
            employeeName = prefs[nameKey]?.takeIf { it.isNotBlank() } ?: defaults.employeeName,
            employeeNameKana = prefs[kanaKey]?.takeIf { it.isNotBlank() } ?: defaults.employeeNameKana,
            salaryEnabled = prefs[salaryEnabledKey]
                ?: if (setupDone) legacyFeatureOn else defaults.salaryEnabled,
            overtimeEnabled = prefs[overtimeEnabledKey] ?: defaults.overtimeEnabled,
            flagEnabled = prefs[flagEnabledKey]
                ?: if (setupDone) legacyFeatureOn else defaults.flagEnabled,
            dailyWageYen = prefs[wageKey] ?: defaults.dailyWageYen,
            overtimeHourYen = prefs[otKey] ?: defaults.overtimeHourYen,
            flagBonusYen = prefs[flagBonusKey] ?: defaults.flagBonusYen,
            monthlyDeductionYen = prefs[deductionKey] ?: defaults.monthlyDeductionYen,
            flagLabelOn = prefs[flagOnKey] ?: defaults.flagLabelOn,
            flagLabelOff = prefs[flagOffKey] ?: defaults.flagLabelOff,
            language = AppLanguage.fromCode(prefs[languageKey]),
            sheetLanguage = AppLanguage.fromCode(prefs[sheetLanguageKey] ?: "ja"),
            sheetTitleCustom = prefs[sheetTitleKey] ?: "",
            uiStyle = app.chamcong.ui.theme.AppUiStyle.fromId(prefs[uiStyleKey]),
        )
    }

    val knownMonths: Flow<List<MonthKey>> = context.dataStore.data.map { prefs ->
        parseMonths(prefs[monthsKey]).ifEmpty { listOf(MonthKey.current()) }
    }

    fun entriesFor(month: MonthKey): Flow<Map<Int, DayEntry>> =
        context.dataStore.data.map { prefs ->
            parseEntries(prefs[monthEntriesKey(month)])
        }

    suspend fun ensureMonth(month: MonthKey) {
        var added = false
        context.dataStore.edit { prefs ->
            val months = parseMonths(prefs[monthsKey]).toMutableSet()
            if (months.add(month)) {
                // Ascending: cũ → mới (trái → phải), khớp ← tháng trước / → tháng sau
                prefs[monthsKey] = encodeMonths(months.sorted())
                added = true
            }
        }
        if (added) bumpRevision()
    }

    /** Create the month after [from] (real calendar). Returns the new key. */
    suspend fun createNextMonth(from: MonthKey): MonthKey {
        val key = MonthKey.from(from.toYearMonth().plusMonths(1))
        ensureMonth(key)
        return key
    }

    suspend fun updateEntry(month: MonthKey, entry: DayEntry) {
        updateEntries(month, listOf(entry))
    }

    /** Ghi nhiều ngày trong một lần (điền kéo theo khoảng). */
    suspend fun updateEntries(month: MonthKey, entries: List<DayEntry>) {
        if (entries.isEmpty()) return
        context.dataStore.edit { prefs ->
            val map = parseEntries(prefs[monthEntriesKey(month)]).toMutableMap()
            for (entry in entries) {
                val cleaned = entry.copy(
                    site = entry.site.trim(),
                    hasFlag = entry.hasFlag && entry.site.isNotBlank() && !WorkRules.isRestSite(entry.site.trim()),
                    overtimeMinutes = entry.overtimeMinutes.coerceIn(0, 12 * 60),
                )
                val empty = cleaned.site.isBlank() && !cleaned.hasFlag && cleaned.overtimeMinutes <= 0
                if (empty) {
                    map.remove(cleaned.day)
                } else {
                    map[cleaned.day] = cleaned
                }
            }
            prefs[monthEntriesKey(month)] = encodeEntries(map)
            val months = parseMonths(prefs[monthsKey]).toMutableSet()
            months.add(month)
            prefs[monthsKey] = encodeMonths(months.sorted())
            prefs[dataRevisionKey] = (prefs[dataRevisionKey] ?: 0L) + 1L
            touchMonthTs(prefs, month)
        }
    }

    suspend fun updateSettings(settings: PaySettings) {
        context.dataStore.edit { prefs ->
            val d = PaySettings()
            prefs[nameKey] = settings.employeeName.trim().ifBlank { d.employeeName }
            prefs[kanaKey] = settings.employeeNameKana.trim().ifBlank { d.employeeNameKana }
            prefs[salaryEnabledKey] = settings.salaryEnabled
            prefs[overtimeEnabledKey] = settings.overtimeEnabled
            prefs[flagEnabledKey] = settings.flagEnabled
            prefs[wageKey] = settings.dailyWageYen.coerceAtLeast(0L)
            prefs[otKey] = settings.overtimeHourYen.coerceAtLeast(0L)
            prefs[flagBonusKey] = settings.flagBonusYen.coerceAtLeast(0L)
            prefs[deductionKey] = settings.monthlyDeductionYen.coerceAtLeast(0L)
            val region = SheetLabelFactory.of(settings.sheetLanguage)
            prefs[flagOnKey] = settings.flagLabelOn.trim().ifBlank { region.drivingOn }
            prefs[flagOffKey] = settings.flagLabelOff.trim().ifBlank { region.driving }
            prefs[languageKey] = settings.language.code
            prefs[sheetLanguageKey] = settings.sheetLanguage.code
            prefs[sheetTitleKey] = settings.sheetTitleCustom.trim()
            prefs[uiStyleKey] = settings.uiStyle.id
            prefs[dataRevisionKey] = (prefs[dataRevisionKey] ?: 0L) + 1L
        }
    }

    suspend fun completeFirstSetup(settings: PaySettings) {
        updateSettings(settings)
        context.dataStore.edit { prefs ->
            prefs[setupDoneKey] = true
            prefs[dataRevisionKey] = (prefs[dataRevisionKey] ?: 0L) + 1L
        }
    }

    /** Wipe all timesheet rows, months, settings — app returns to first-run setup. */
    suspend fun clearAllData() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    val dataRevision: Flow<Long> = context.dataStore.data.map { prefs ->
        prefs[dataRevisionKey] ?: 0L
    }

    val boundCloudUid: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[cloudUidKey]
    }

    suspend fun setBoundCloudUid(uid: String?) {
        context.dataStore.edit { prefs ->
            if (uid.isNullOrBlank()) prefs.remove(cloudUidKey) else prefs[cloudUidKey] = uid
        }
    }

    private suspend fun bumpRevision() {
        context.dataStore.edit { prefs ->
            prefs[dataRevisionKey] = (prefs[dataRevisionKey] ?: 0L) + 1L
        }
    }

    /** Full local snapshot for per-user Google cloud sync. */
    suspend fun exportCloudBackup(): JSONObject {
        val prefs = context.dataStore.data.first()
        val months = parseMonths(prefs[monthsKey]).ifEmpty { listOf(MonthKey.current()) }
        val settingsObj = JSONObject()
            .put("employeeName", prefs[nameKey] ?: PaySettings().employeeName)
            .put("employeeNameKana", prefs[kanaKey] ?: "")
            .put("salaryEnabled", prefs[salaryEnabledKey] ?: false)
            .put("overtimeEnabled", prefs[overtimeEnabledKey] ?: PaySettings().overtimeEnabled)
            .put("flagEnabled", prefs[flagEnabledKey] ?: false)
            .put("dailyWageYen", prefs[wageKey] ?: 0L)
            .put("overtimeHourYen", prefs[otKey] ?: 0L)
            .put("flagBonusYen", prefs[flagBonusKey] ?: 0L)
            .put("monthlyDeductionYen", prefs[deductionKey] ?: 0L)
            .put("flagLabelOn", prefs[flagOnKey] ?: "")
            .put("flagLabelOff", prefs[flagOffKey] ?: "")
            .put("language", prefs[languageKey] ?: AppLanguage.VI.code)
            .put("sheetLanguage", prefs[sheetLanguageKey] ?: AppLanguage.JA.code)
            .put("sheetTitleCustom", prefs[sheetTitleKey] ?: "")
            .put("uiStyle", prefs[uiStyleKey] ?: app.chamcong.ui.theme.AppUiStyle.DEFAULT.id)
            .put("setupDone", prefs[setupDoneKey] ?: false)
        val monthsArr = JSONArray()
        months.forEach { m ->
            monthsArr.put(JSONObject().put("y", m.year).put("m", m.month))
        }
        val entriesObj = JSONObject()
        months.forEach { month ->
            val key = monthStorageKey(month)
            entriesObj.put(key, JSONArray(prefs[monthEntriesKey(month)] ?: "[]"))
        }
        val monthTs = parseMonthTs(prefs[monthTsKey])
        val monthTsObj = JSONObject()
        var newestMonthTs = 0L
        months.forEach { month ->
            val key = monthStorageKey(month)
            val ts = monthTs[key] ?: 0L
            if (ts > 0L) {
                monthTsObj.put(key, ts)
                newestMonthTs = maxOf(newestMonthTs, ts)
            }
        }
        // Never stamp "now" here — that made empty/default local always beat cloud.
        val rev = prefs[dataRevisionKey] ?: 0L
        val updatedAt = maxOf(rev, newestMonthTs)
        return JSONObject()
            .put("v", 2)
            .put("updatedAt", updatedAt)
            .put("settings", settingsObj)
            .put("months", monthsArr)
            .put("entries", entriesObj)
            .put("monthTs", monthTsObj)
    }

    /**
     * Union local + cloud months. Same year-month → newer monthTs wins; if no ts,
     * keep the side with more filled days (never invent "now").
     * Settings: prefer non-default / richer profile, then newer updatedAt.
     */
    fun mergeCloudBackups(local: JSONObject, cloud: JSONObject): JSONObject {
        val localUpdated = local.optLong("updatedAt", 0L)
        val cloudUpdated = cloud.optLong("updatedAt", 0L)
        val localMonths = parseMonths(local.optJSONArray("months")?.toString())
        val cloudMonths = parseMonths(cloud.optJSONArray("months")?.toString())
        val allMonths = (localMonths + cloudMonths).distinct().sorted()
            .ifEmpty { listOf(MonthKey.current()) }

        val localEntries = local.optJSONObject("entries") ?: JSONObject()
        val cloudEntries = cloud.optJSONObject("entries") ?: JSONObject()
        val localTs = parseMonthTsObject(local.optJSONObject("monthTs"))
        val cloudTs = parseMonthTsObject(cloud.optJSONObject("monthTs"))

        val mergedEntries = JSONObject()
        val mergedTs = JSONObject()
        val monthsArr = JSONArray()
        allMonths.forEach { month ->
            monthsArr.put(JSONObject().put("y", month.year).put("m", month.month))
            val key = monthStorageKey(month)
            val lArr = localEntries.optJSONArray(key)
            val cArr = cloudEntries.optJSONArray(key)
            val pickLocal = when {
                lArr != null && cArr == null -> true
                lArr == null && cArr != null -> false
                lArr != null && cArr != null -> {
                    val lt = localTs[key] ?: 0L
                    val ct = cloudTs[key] ?: 0L
                    when {
                        lt > 0L && ct > 0L -> lt >= ct
                        lt > 0L && ct == 0L -> true
                        lt == 0L && ct > 0L -> false
                        else -> filledDayCount(lArr) >= filledDayCount(cArr)
                    }
                }
                else -> true
            }
            val chosen = if (pickLocal) lArr else cArr
            if (chosen != null) {
                mergedEntries.put(key, chosen)
            }
            val ts = when {
                pickLocal && (localTs[key] ?: 0L) > 0L -> localTs[key]!!
                !pickLocal && (cloudTs[key] ?: 0L) > 0L -> cloudTs[key]!!
                else -> maxOf(localTs[key] ?: 0L, cloudTs[key] ?: 0L)
            }
            if (ts > 0L) mergedTs.put(key, ts)
        }

        val localSettings = local.optJSONObject("settings")
        val cloudSettings = cloud.optJSONObject("settings")
        val settings = pickBetterSettings(localSettings, cloudSettings, localUpdated, cloudUpdated)

        return JSONObject()
            .put("v", 2)
            .put("updatedAt", maxOf(localUpdated, cloudUpdated))
            .put("settings", settings)
            .put("months", monthsArr)
            .put("entries", mergedEntries)
            .put("monthTs", mergedTs)
    }

    private fun filledDayCount(arr: JSONArray?): Int {
        if (arr == null) return 0
        var n = 0
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            if (o.optString("s", "").isNotBlank()) n++
        }
        return n
    }

    private fun pickBetterSettings(
        local: JSONObject?,
        cloud: JSONObject?,
        localUpdated: Long,
        cloudUpdated: Long,
    ): JSONObject {
        if (local == null) return cloud ?: JSONObject()
        if (cloud == null) return local
        val localScore = settingsQuality(local)
        val cloudScore = settingsQuality(cloud)
        return when {
            localScore > cloudScore -> local
            cloudScore > localScore -> cloud
            localUpdated >= cloudUpdated -> local
            else -> cloud
        }
    }

    /** Higher = more like a real filled profile (not placeholder defaults). */
    private fun settingsQuality(s: JSONObject): Int {
        val defaults = PaySettings()
        var score = 0
        val name = s.optString("employeeName", "").trim()
        if (name.isNotBlank() && !name.equals(defaults.employeeName, ignoreCase = true)) score += 5
        val kana = s.optString("employeeNameKana", "").trim()
        if (kana.isNotBlank() && !kana.equals(defaults.employeeNameKana, ignoreCase = true)) score += 3
        if (s.optBoolean("setupDone", false)) score += 1
        if (s.optLong("dailyWageYen", 0L) > 0L) score += 1
        if (s.optLong("overtimeHourYen", 0L) > 0L) score += 1
        if (s.optString("sheetTitleCustom", "").isNotBlank()) score += 1
        return score
    }

    /**
     * Replace local data with a cloud snapshot belonging to one Google account.
     * Call only after switching/binding that account's uid.
     */
    suspend fun importCloudBackup(raw: JSONObject) {
        context.dataStore.edit { prefs ->
            prefs.clear()
            val settings = raw.optJSONObject("settings") ?: JSONObject()
            prefs[nameKey] = settings.optString("employeeName", PaySettings().employeeName)
            prefs[kanaKey] = settings.optString("employeeNameKana", "")
            prefs[salaryEnabledKey] = settings.optBoolean("salaryEnabled", false)
            prefs[overtimeEnabledKey] = settings.optBoolean(
                "overtimeEnabled",
                PaySettings().overtimeEnabled,
            )
            prefs[flagEnabledKey] = settings.optBoolean("flagEnabled", false)
            prefs[wageKey] = settings.optLong("dailyWageYen", 0L)
            prefs[otKey] = settings.optLong("overtimeHourYen", 0L)
            prefs[flagBonusKey] = settings.optLong("flagBonusYen", 0L)
            prefs[deductionKey] = settings.optLong("monthlyDeductionYen", 0L)
            prefs[flagOnKey] = settings.optString("flagLabelOn", "")
            prefs[flagOffKey] = settings.optString("flagLabelOff", "")
            prefs[languageKey] = settings.optString("language", AppLanguage.VI.code)
            prefs[sheetLanguageKey] = settings.optString("sheetLanguage", AppLanguage.JA.code)
            prefs[sheetTitleKey] = settings.optString("sheetTitleCustom", "")
            prefs[uiStyleKey] = app.chamcong.ui.theme.AppUiStyle.fromId(
                settings.optString("uiStyle", app.chamcong.ui.theme.AppUiStyle.DEFAULT.id),
            ).id
            prefs[setupDoneKey] = settings.optBoolean("setupDone", true)
            val months = parseMonths(raw.optJSONArray("months")?.toString()).ifEmpty {
                listOf(MonthKey.current())
            }
            prefs[monthsKey] = encodeMonths(months.sorted())
            val entries = raw.optJSONObject("entries") ?: JSONObject()
            months.forEach { month ->
                val key = monthStorageKey(month)
                val arr = entries.optJSONArray(key)
                if (arr != null) {
                    prefs[monthEntriesKey(month)] = arr.toString()
                }
            }
            val monthTs = raw.optJSONObject("monthTs")
            if (monthTs != null && monthTs.length() > 0) {
                prefs[monthTsKey] = monthTs.toString()
            }
            // Keep imported clock (do not stamp "now" — that breaks later merges).
            val importedAt = raw.optLong("updatedAt", 1L).coerceAtLeast(1L)
            prefs[dataRevisionKey] = importedAt
        }
    }

    suspend fun addAdjacentMonth(from: MonthKey, next: Boolean): MonthKey {
        val ym = from.toYearMonth().let { if (next) it.plusMonths(1) else it.minusMonths(1) }
        val key = MonthKey.from(ym)
        ensureMonth(key)
        return key
    }

    /**
     * Remove a month and its day entries.
     * Always keeps ≥1 month: if it was the last one, clears its days and stays on it
     * (or switches to the real calendar month when that last tab was a different month).
     * @return month that should be selected after delete
     */
    suspend fun deleteMonth(month: MonthKey): MonthKey {
        var nextSelected = MonthKey.current()
        context.dataStore.edit { prefs ->
            val existing = parseMonths(prefs[monthsKey]).distinct()
            prefs.remove(monthEntriesKey(month))

            val remaining = existing.filterNot { it == month }.toMutableList()
            if (remaining.isEmpty()) {
                val fallback = MonthKey.current()
                remaining.add(fallback)
                nextSelected = fallback
            } else {
                val sorted = remaining.sorted()
                nextSelected = sorted.lastOrNull { it < month }
                    ?: sorted.firstOrNull { it > month }
                    ?: sorted.last()
            }
            prefs[monthsKey] = encodeMonths(remaining.sorted())
            prefs[dataRevisionKey] = (prefs[dataRevisionKey] ?: 0L) + 1L
            val tsMap = parseMonthTs(prefs[monthTsKey]).toMutableMap()
            tsMap.remove(monthStorageKey(month))
            prefs[monthTsKey] = encodeMonthTs(tsMap)
        }
        return nextSelected
    }

    private fun monthStorageKey(month: MonthKey) = "${month.year}-${month.month}"

    private fun monthEntriesKey(month: MonthKey) =
        stringPreferencesKey("entries_${month.year}_${month.month}")

    private fun touchMonthTs(prefs: androidx.datastore.preferences.core.MutablePreferences, month: MonthKey) {
        val map = parseMonthTs(prefs[monthTsKey]).toMutableMap()
        map[monthStorageKey(month)] = System.currentTimeMillis()
        prefs[monthTsKey] = encodeMonthTs(map)
    }

    private fun parseMonthTs(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            parseMonthTsObject(JSONObject(raw))
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun parseMonthTsObject(obj: JSONObject?): Map<String, Long> {
        if (obj == null) return emptyMap()
        return buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optLong(k, 0L)
                if (v > 0L) put(k, v)
            }
        }
    }

    private fun encodeMonthTs(map: Map<String, Long>): String {
        val o = JSONObject()
        map.forEach { (k, v) -> if (v > 0L) o.put(k, v) }
        return o.toString()
    }

    private fun parseMonths(raw: String?): List<MonthKey> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(MonthKey(o.getInt("y"), o.getInt("m")))
                }
            }.sorted()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeMonths(months: List<MonthKey>): String {
        val arr = JSONArray()
        months.forEach { m ->
            arr.put(JSONObject().put("y", m.year).put("m", m.month))
        }
        return arr.toString()
    }

    private fun parseEntries(raw: String?): Map<Int, DayEntry> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val day = o.getInt("d")
                    val site = o.optString("s", "")
                    val ot = if (o.has("ot")) {
                        o.optInt("ot", 0).coerceIn(0, 12 * 60)
                    } else {
                        WorkRules.parseOvertimeHours(site) * 60
                    }
                    put(
                        day,
                        DayEntry(
                            day = day,
                            site = site,
                            hasFlag = o.optBoolean("drv", false) || o.optBoolean("flag", false),
                            overtimeMinutes = ot,
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeEntries(map: Map<Int, DayEntry>): String {
        val arr = JSONArray()
        map.values.sortedBy { it.day }.forEach { e ->
            arr.put(
                JSONObject()
                    .put("d", e.day)
                    .put("s", e.site)
                    .put("flag", e.hasFlag)
                    .put("drv", e.hasFlag)
                    .put("ot", e.overtimeMinutes.coerceIn(0, 12 * 60)),
            )
        }
        return arr.toString()
    }
}
