package app.chamcong.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import app.chamcong.data.AppLanguage
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.selects.select
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

/**
 * Resolves a short construction-site label from GPS in the **sheet-region** language.
 * Prefer city-level **with** suffix: JA 春日部市 · KO 가스카베시 · ZH-TW 春日部市.
 */
object LocationSiteResolver {

    /** In-memory fix refreshed on app open / each site lookup. */
    @Volatile
    private var latestFix: Location? = null

    // Prefer city-level (市 / 시) over ward/town.
    private val JP_SHI = Regex("""([\u3040-\u30FF\u4E00-\u9FFFァ-ヶー・]+市)""")
    private val JP_WARD = Regex("""([\u3040-\u30FF\u4E00-\u9FFFァ-ヶー・]+(?:区|町|村))""")
    private val KO_SI = Regex("""([가-힣]+시)""")
    private val KO_GU = Regex("""([가-힣]+(?:군|구))""")
    private val ZH_SHI = Regex("""([\u4E00-\u9FFF]+市)""")
    private val ZH_OTHER = Regex("""([\u4E00-\u9FFF]+(?:區|区|縣|县|鎮|镇|鄉|乡))""")
    private val VI_CITY = Regex(
        """((?:Thành phố|TP\.?)\s+[\p{L}0-9'’\- ]+)""",
        RegexOption.IGNORE_CASE,
    )
    private val VI_OTHER = Regex(
        """((?:Tỉnh|Quận|Huyện|Phường|Xã|Thị trấn)\s+[\p{L}0-9'’\- ]+)""",
        RegexOption.IGNORE_CASE,
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    /**
     * Warm GPS as soon as the app is opened so “Vị trí hiện tại” uses a fresh fix.
     * No-op without permission / when location is off.
     */
    suspend fun refreshOnAppOpen(context: Context) {
        if (!hasLocationPermission(context) || !isLocationEnabled(context)) return
        withContext(Dispatchers.IO) {
            withTimeoutOrNull(6_000L) { fetchNewestLocation(context, forceFresh = true) }
        }
    }

    suspend fun resolveSiteName(
        context: Context,
        language: AppLanguage,
    ): Result<String> = withContext(Dispatchers.IO) {
        if (!hasLocationPermission(context)) {
            return@withContext Result.failure(IllegalStateException("need_location_permission"))
        }
        if (!isLocationEnabled(context)) {
            return@withContext Result.failure(IllegalStateException("location_disabled"))
        }

        // Prefer warm fix from app-open; otherwise race network+GPS (fast).
        val location = withTimeoutOrNull(5_000L) {
            fetchNewestLocation(context, forceFresh = false)
        } ?: return@withContext Result.failure(IllegalStateException("no_location"))

        // JA / KO / ZH-TW: Nominatim first (device Geocoder often returns "Kasukabe").
        // Must be 春日部市 / 가스카베시 / 春日部市 — never Latin.
        val name = withTimeoutOrNull(6_000L) {
            resolveNativeCityName(
                context = context,
                lat = location.latitude,
                lon = location.longitude,
                language = language,
            )
        }.orEmpty()

        if (name.isBlank() || !isNativeName(name, language)) {
            Result.failure(IllegalStateException("empty_address"))
        } else {
            Result.success(name)
        }
    }

    private suspend fun resolveNativeCityName(
        context: Context,
        lat: Double,
        lon: Double,
        language: AppLanguage,
    ): String? {
        val preferNominatimFirst = language == AppLanguage.JA ||
            language == AppLanguage.KO ||
            language == AppLanguage.ZH_TW

        if (preferNominatimFirst) {
            reverseNominatimCity(lat, lon, language)
                ?.takeIf { isNativeName(it, language) }
                ?.let { return it }
            // Fallback: scan Geocoder lines for native 市/시 only (ignore Latin).
            return deviceNativeCity(context, lat, lon, language)
        }

        return coroutineScope {
            val nominatim = async {
                reverseNominatimCity(lat, lon, language)
                    ?.takeIf { isNativeName(it, language) }
            }
            val device = async { deviceNativeCity(context, lat, lon, language) }
            var pending = listOf(nominatim, device)
            while (pending.isNotEmpty()) {
                val (job, value) = select {
                    pending.forEach { def ->
                        def.onAwait { result -> def to result }
                    }
                }
                pending = pending.filter { it != job }
                if (!value.isNullOrBlank() && isNativeName(value, language)) {
                    pending.forEach { it.cancel() }
                    return@coroutineScope value
                }
            }
            null
        }
    }

    private suspend fun deviceNativeCity(
        context: Context,
        lat: Double,
        lon: Double,
        language: AppLanguage,
    ): String? {
        if (!Geocoder.isPresent()) return null
        return reverseGeocodeAll(context, lat, lon, localeOf(language))
            .map { formatSiteName(it, language).trim() }
            .filter { it.isNotBlank() && isNativeName(it, language) }
            .maxByOrNull { scoreSiteLabel(it, language) }
    }

    private fun scoreSiteLabel(candidate: String, language: AppLanguage): Int {
        val shiBonus = when (language) {
            AppLanguage.JA, AppLanguage.ZH_TW -> if (candidate.endsWith("市")) 10 else 0
            AppLanguage.KO -> if (candidate.endsWith("시")) 10 else 0
            else -> 0
        }
        return scriptScore(candidate, language) + shiBonus
    }

    /**
     * Reject Latin transliterations ("Kasukabe", "Kasukabe市", "Saitama市") and postal junk.
     * JA/KO/ZH-TW must be native script only — 春日部市 / 가스카베시 / 春日部市.
     */
    fun isNativeName(text: String, language: AppLanguage): Boolean {
        if (text.isBlank()) return false
        if (text.contains('〒') || text.contains('@')) return false
        val hasLatin = text.any { it in 'A'..'Z' || it in 'a'..'z' }
        return when (language) {
            AppLanguage.JA -> !hasLatin &&
                text.any { it in '\u3040'..'\u30FF' || it in '\u4E00'..'\u9FFF' }
            AppLanguage.KO -> !hasLatin && text.any { it in '\uAC00'..'\uD7A3' }
            AppLanguage.ZH_TW -> !hasLatin && text.any { it in '\u4E00'..'\u9FFF' }
            AppLanguage.VI, AppLanguage.EN -> true
        }
    }

    fun localeOf(language: AppLanguage): Locale = when (language) {
        AppLanguage.VI -> Locale.forLanguageTag("vi-VN")
        AppLanguage.JA -> Locale.forLanguageTag("ja-JP")
        AppLanguage.KO -> Locale.forLanguageTag("ko-KR")
        AppLanguage.ZH_TW -> Locale.forLanguageTag("zh-Hant-TW")
        AppLanguage.EN -> Locale.forLanguageTag("en-US")
    }

    /**
     * City-level place name in the sheet-region language, **keeping** 市/시.
     * JA: 春日部市 · KO: 가스카베시 · ZH-TW: 春日部市
     */
    fun formatSiteName(address: Address, language: AppLanguage): String {
        val locality = clean(address.locality)
        val subLocality = clean(address.subLocality)
        val subAdmin = clean(address.subAdminArea)
        val admin = clean(address.adminArea)
        val thoroughfare = clean(address.thoroughfare)
        val feature = clean(address.featureName)
        val lines = buildList {
            for (i in 0..address.maxAddressLineIndex.coerceAtLeast(-1)) {
                clean(address.getAddressLine(i))?.let { add(it) }
            }
        }
        val parts = listOfNotNull(locality, subLocality, subAdmin, admin, thoroughfare, feature) + lines

        fun extractShi(text: String): String? = when (language) {
            AppLanguage.JA -> JP_SHI.find(text)?.groupValues?.getOrNull(1)
            AppLanguage.KO -> KO_SI.find(text)?.groupValues?.getOrNull(1)
            AppLanguage.ZH_TW -> ZH_SHI.find(text)?.groupValues?.getOrNull(1)
            AppLanguage.VI -> VI_CITY.find(text)?.groupValues?.getOrNull(1)?.trim()
            AppLanguage.EN -> null
        }

        fun extractWard(text: String): String? = when (language) {
            AppLanguage.JA -> JP_WARD.find(text)?.groupValues?.getOrNull(1)
            AppLanguage.KO -> KO_GU.find(text)?.groupValues?.getOrNull(1)
            AppLanguage.ZH_TW -> ZH_OTHER.find(text)?.groupValues?.getOrNull(1)
            AppLanguage.VI -> VI_OTHER.find(text)?.groupValues?.getOrNull(1)?.trim()
            AppLanguage.EN -> null
        }

        fun isShiLabel(value: String): Boolean = when (language) {
            AppLanguage.JA, AppLanguage.ZH_TW -> value.endsWith("市")
            AppLanguage.KO -> value.endsWith("시")
            AppLanguage.VI -> value.contains("Thành phố", ignoreCase = true) ||
                value.contains("TP", ignoreCase = true)
            AppLanguage.EN -> value.endsWith("City", ignoreCase = true)
        }

        fun ensureShiSuffix(raw: String): String {
            val v = raw.trim()
            if (v.isEmpty() || !isNativeName(v, language)) return ""
            return ensureShiSuffixStandalone(v, language)
        }

        fun ok(value: String): Boolean =
            looksLikePlace(value) && isNativeName(value, language)

        // 1) Prefer locality/subAdmin that is already a 市 / 시 label (native script)
        listOf(locality, subLocality, subAdmin)
            .filterNotNull()
            .firstOrNull { isShiLabel(it) && ok(it) }
            ?.let { return it }

        // 2) Extract 市 / 시 from any localized field / address line
        for (part in parts) {
            val shi = extractShi(part) ?: continue
            if (ok(shi)) return shi
        }

        // 3) Locality matching region script → keep/add 市/시
        listOf(locality, subLocality, subAdmin)
            .filterNotNull()
            .firstOrNull { ok(it) }
            ?.let { return ensureShiSuffix(it) }

        // 4) Ward / district only if no city-level name exists
        for (part in parts) {
            val ward = extractWard(part) ?: continue
            if (ok(ward)) return ward
        }

        // 5) Short fallbacks — still must be native script (never "Kasukabe")
        listOfNotNull(locality, subLocality, subAdmin, admin, feature)
            .firstOrNull { ok(it) }
            ?.let { return ensureShiSuffix(it) }
        lines.firstOrNull { ok(shorten(it)) }
            ?.let { return ensureShiSuffix(shorten(it)) }
        return ""
    }

    /**
     * Localized city label via Nominatim (accept-language), e.g.
     * ja→春日部市, ko→가스카베시, zh-TW→春日部市.
     */
    private fun reverseNominatimCity(
        lat: Double,
        lon: Double,
        language: AppLanguage,
    ): String? {
        val langTag = when (language) {
            AppLanguage.VI -> "vi"
            AppLanguage.JA -> "ja"
            AppLanguage.KO -> "ko"
            AppLanguage.ZH_TW -> "zh-TW"
            AppLanguage.EN -> "en"
        }
        val url = URL(
            "https://nominatim.openstreetmap.org/reverse" +
                "?format=jsonv2" +
                "&lat=${URLEncoder.encode(lat.toString(), "UTF-8")}" +
                "&lon=${URLEncoder.encode(lon.toString(), "UTF-8")}" +
                "&zoom=10" +
                "&addressdetails=1" +
                "&accept-language=${URLEncoder.encode(langTag, "UTF-8")}",
        )
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 4_000
            readTimeout = 4_000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "ChamCong/${app.chamcong.BuildConfig.VERSION_NAME} (Android)")
            setRequestProperty("Accept-Language", langTag)
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val address = JSONObject(body).optJSONObject("address") ?: return null
            val raw = listOf(
                address.optString("city"),
                address.optString("town"),
                address.optString("municipality"),
                address.optString("city_district"),
                address.optString("village"),
            ).map { it.trim() }
                .firstOrNull { it.isNotBlank() && looksLikePlace(it) && isNativeName(it, language) }
                ?: return null
            ensureShiSuffixStandalone(raw, language).takeIf { isNativeName(it, language) }
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun ensureShiSuffixStandalone(raw: String, language: AppLanguage): String {
        val v = raw.trim()
        if (v.isEmpty()) return v
        return when (language) {
            AppLanguage.JA, AppLanguage.ZH_TW ->
                if (v.endsWith("市") || v.endsWith("区") || v.endsWith("區") ||
                    v.endsWith("町") || v.endsWith("村") || v.endsWith("縣")
                ) v else v + "市"
            AppLanguage.KO ->
                if (v.endsWith("시") || v.endsWith("군") || v.endsWith("구")) v else v + "시"
            else -> v
        }
    }

    private fun shorten(value: String): String =
        value.substringBefore(',')
            .substringBefore('、')
            .substringBefore('，')
            .trim()

    private fun clean(value: String?): String? {
        val v = value?.trim().orEmpty()
        if (v.isEmpty()) return null
        if (v.contains('+')) return null // Plus Code
        if (v.all { it.isDigit() || it == '-' || it == ' ' || it == '番' || it == '号' }) return null
        return v
    }

    private fun looksLikePlace(value: String): Boolean {
        if (value.length > 24) return false
        if (value.contains('〒') || value.contains('@')) return false
        if (value.count { it.isDigit() } >= 3) return false
        if (value.count { it == ',' || it == '、' || it == '，' || it == ' ' } >= 2) return false
        return true
    }

    /** Higher = better match for the sheet-region language. */
    fun scriptScore(text: String, language: AppLanguage): Int {
        if (text.isBlank()) return 0
        val hasHangul = text.any { it in '\uAC00'..'\uD7A3' }
        val hasKana = text.any { it in '\u3040'..'\u30FF' }
        val hasHan = text.any { it in '\u4E00'..'\u9FFF' }
        val hasLatin = text.any { it in 'A'..'Z' || it in 'a'..'z' }
        return when (language) {
            AppLanguage.KO -> when {
                hasHangul -> 3
                hasHan || hasKana -> 1
                hasLatin -> 1
                else -> 0
            }
            AppLanguage.JA -> when {
                hasKana || (hasHan && text.any { it == '市' || it == '区' || it == '町' || it == '村' }) -> 3
                hasHan -> 2
                hasLatin -> 1
                else -> 0
            }
            AppLanguage.ZH_TW -> when {
                hasHan -> 3
                hasLatin -> 1
                else -> 0
            }
            AppLanguage.VI -> when {
                text.any { it.isLetter() && it.code > 127 } ||
                    text.contains("Thành", ignoreCase = true) ||
                    text.contains("Quận", ignoreCase = true) ||
                    text.contains("Phường", ignoreCase = true) ||
                    text.contains("Tỉnh", ignoreCase = true) -> 3
                hasLatin -> 2
                else -> 0
            }
            AppLanguage.EN -> when {
                hasLatin && !hasHangul && !hasKana -> 3
                hasLatin -> 2
                else -> 0
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchNewestLocation(
        context: Context,
        forceFresh: Boolean,
    ): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val now = System.currentTimeMillis()
        // Warm cache from app-open — use immediately for snappy toolbar tap.
        if (!forceFresh) {
            latestFix?.let { cached ->
                if (now - cached.time <= 60_000L) return cached
            }
            lastKnownLocation(lm)?.let { known ->
                if (now - known.time <= 30_000L) {
                    latestFix = known
                    return known
                }
            }
        }
        val fresh = raceFreshLocation(lm)
        if (fresh != null) {
            latestFix = fresh
            return fresh
        }
        latestFix?.let { cached ->
            if (now - cached.time <= 120_000L) return cached
        }
        return lastKnownLocation(lm)?.also { latestFix = it }
    }

    @SuppressLint("MissingPermission")
    private fun lastKnownLocation(lm: LocationManager): Location? {
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return providers
            .mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
    }

    /** Network + GPS in parallel — first fix wins (network is usually quicker). */
    @SuppressLint("MissingPermission")
    private suspend fun raceFreshLocation(lm: LocationManager): Location? = coroutineScope {
        val network = async {
            if (!lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) return@async null
            withTimeoutOrNull(2_500L) {
                requestLocationFromProvider(lm, LocationManager.NETWORK_PROVIDER)
            }
        }
        val gps = async {
            if (!lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) return@async null
            withTimeoutOrNull(4_000L) {
                requestLocationFromProvider(lm, LocationManager.GPS_PROVIDER)
            }
        }
        var pending = listOf(network, gps)
        while (pending.isNotEmpty()) {
            val (job, value) = select {
                pending.forEach { def ->
                    def.onAwait { result -> def to result }
                }
            }
            pending = pending.filter { it != job }
            if (value != null) {
                pending.forEach { it.cancel() }
                return@coroutineScope value
            }
        }
        null
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestLocationFromProvider(
        lm: LocationManager,
        provider: String,
    ): Location? = suspendCancellableCoroutine { cont ->
        val finished = AtomicBoolean(false)
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (!finished.compareAndSet(false, true)) return
                runCatching { lm.removeUpdates(this) }
                if (cont.isActive) cont.resume(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) {
                if (!finished.compareAndSet(false, true)) return
                runCatching { lm.removeUpdates(this) }
                if (cont.isActive) cont.resume(null)
            }
        }
        cont.invokeOnCancellation {
            runCatching { lm.removeUpdates(listener) }
        }
        try {
            lm.requestLocationUpdates(
                provider,
                0L,
                0f,
                listener,
                Looper.getMainLooper(),
            )
        } catch (_: Exception) {
            if (finished.compareAndSet(false, true) && cont.isActive) {
                cont.resume(null)
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeAll(
        context: Context,
        lat: Double,
        lon: Double,
        locale: Locale,
    ): List<Address> {
        val geocoder = Geocoder(context, locale)
        return if (Build.VERSION.SDK_INT >= 33) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(lat, lon, 8) { list ->
                    if (cont.isActive) cont.resume(list)
                }
            }
        } else {
            runCatching {
                geocoder.getFromLocation(lat, lon, 8).orEmpty()
            }.getOrDefault(emptyList())
        }
    }
}
