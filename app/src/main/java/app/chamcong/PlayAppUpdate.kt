package app.chamcong

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.requestAppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface PlayUpdateOutcome {
    data object AlreadyLatest : PlayUpdateOutcome
    data object UpdateStarted : PlayUpdateOutcome
    data class Failed(val message: String) : PlayUpdateOutcome
    data object OpenedStore : PlayUpdateOutcome
}

object PlayAppUpdate {
    private const val PLAY_DETAILS = "market://details?id=app.chamcong"
    private const val PLAY_WEB = "https://play.google.com/store/apps/details?id=app.chamcong"

    fun openPlayStore(activity: Activity) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_DETAILS)).apply {
            setPackage("com.android.vending")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val web = Intent(Intent.ACTION_VIEW, Uri.parse(PLAY_WEB)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { activity.startActivity(market) }
            .recoverCatching { activity.startActivity(web) }
    }

    /**
     * Flexible Play In-App Update. Falls back to opening the store listing when
     * Play reports no update flow (sideload / emulator / not published yet).
     */
    suspend fun checkAndStartFlexible(
        activity: Activity,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
        openStoreIfUnavailable: Boolean,
    ): PlayUpdateOutcome = withContext(Dispatchers.Main) {
        try {
            val manager = AppUpdateManagerFactory.create(activity)
            val info = withContext(Dispatchers.IO) { manager.requestAppUpdateInfo() }
            val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            if (!available) {
                return@withContext if (info.updateAvailability() == UpdateAvailability.UPDATE_NOT_AVAILABLE) {
                    PlayUpdateOutcome.AlreadyLatest
                } else if (openStoreIfUnavailable) {
                    openPlayStore(activity)
                    PlayUpdateOutcome.OpenedStore
                } else {
                    PlayUpdateOutcome.AlreadyLatest
                }
            }
            val started = manager.startUpdateFlowForResult(
                info,
                updateLauncher,
                AppUpdateOptions.newBuilder(AppUpdateType.FLEXIBLE).build(),
            )
            if (started) PlayUpdateOutcome.UpdateStarted
            else {
                if (openStoreIfUnavailable) {
                    openPlayStore(activity)
                    PlayUpdateOutcome.OpenedStore
                } else {
                    PlayUpdateOutcome.Failed("startUpdateFlowForResult=false")
                }
            }
        } catch (e: Exception) {
            if (openStoreIfUnavailable) {
                openPlayStore(activity)
                PlayUpdateOutcome.OpenedStore
            } else {
                PlayUpdateOutcome.Failed(e.message ?: e.javaClass.simpleName)
            }
        }
    }

    /** Silent launch check: start flexible update only when Play says one is ready. */
    suspend fun softCheckFlexible(
        activity: Activity,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
    ) {
        checkAndStartFlexible(activity, updateLauncher, openStoreIfUnavailable = false)
    }
}
