package app.chamcong.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import app.chamcong.data.AppLanguage
import app.chamcong.data.AttendanceRepository
import app.chamcong.data.MonthKey
import app.chamcong.data.PaySettings
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class CloudAccountState(
    val signedIn: Boolean = false,
    val email: String? = null,
    val displayName: String? = null,
    val uid: String? = null,
    val busy: Boolean = false,
    val message: String? = null,
    val configured: Boolean = false,
)

/**
 * Per-user Google account sync: each Firebase Auth uid owns
 * `users/{uid}/data/backup` — other accounts never see that document.
 */
class CloudAccountSync(
    private val context: Context,
    private val repo: AttendanceRepository,
    private val scope: CoroutineScope,
) {
    private val auth: FirebaseAuth? = runCatching {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
        FirebaseAuth.getInstance()
    }.getOrNull()

    private val db: FirebaseFirestore? = runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    private val credentials = CredentialManager.create(context)

    private val _state = MutableStateFlow(
        CloudAccountState(configured = isConfigured()),
    )
    val state: StateFlow<CloudAccountState> = _state.asStateFlow()

    private var pushJob: Job? = null

    init {
        auth?.addAuthStateListener { fa ->
            publishUser(fa.currentUser)
        }
        publishUser(auth?.currentUser)
        scope.launch {
            repo.dataRevision.distinctUntilChanged().collect { rev ->
                if (rev > 0L && auth?.currentUser != null) {
                    schedulePush()
                }
            }
        }
    }

    fun isConfigured(): Boolean =
        auth != null && db != null && webClientId().isNotBlank()

    private fun webClientId(): String {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (resId == 0) return ""
        return runCatching { context.getString(resId) }.getOrDefault("").trim()
    }

    private fun publishUser(user: FirebaseUser?) {
        _state.value = _state.value.copy(
            signedIn = user != null,
            email = user?.email,
            displayName = user?.displayName,
            uid = user?.uid,
            configured = isConfigured(),
        )
    }

    suspend fun signIn(activity: Activity): Result<Unit> = withContext(Dispatchers.Main) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("missing_firebase_config"),
            )
        }
        val clientId = webClientId()
        _state.value = _state.value.copy(busy = true, message = null)
        try {
            // 1) One-tap. 2) On failure (NoCredential / reauth 16 / …) → interactive SiWG.
            val result = try {
                credentials.getCredential(
                    activity,
                    GetCredentialRequest.Builder()
                        .addCredentialOption(
                            GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId(clientId)
                                .setAutoSelectEnabled(false)
                                .build(),
                        )
                        .build(),
                )
            } catch (e: GetCredentialException) {
                if (e is GetCredentialCancellationException) {
                    throw e
                }
                runCatching {
                    credentials.clearCredentialState(ClearCredentialStateRequest())
                }
                credentials.getCredential(
                    activity,
                    GetCredentialRequest.Builder()
                        .addCredentialOption(
                            GetSignInWithGoogleOption.Builder(clientId).build(),
                        )
                        .build(),
                )
            }
            completeGoogleCredential(result)
        } catch (e: GetCredentialException) {
            Result.failure(e)
        } catch (e: GoogleIdTokenParsingException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _state.value = _state.value.copy(busy = false)
        }
    }

    private suspend fun completeGoogleCredential(result: GetCredentialResponse): Result<Unit> {
        val cred = result.credential
        if (cred !is CustomCredential ||
            cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return Result.failure(IllegalStateException("unexpected_credential"))
        }
        val googleId = GoogleIdTokenCredential.createFrom(cred.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleId.idToken, null)
        val authResult = auth!!.signInWithCredential(firebaseCred).await()
        val user = authResult.user
            ?: return Result.failure(IllegalStateException("no_user"))
        bindAccountAndRestore(user.uid)
        publishUser(user)
        return Result.success(Unit)
    }

    suspend fun signOut(): Result<Unit> = withContext(Dispatchers.IO) {
        _state.value = _state.value.copy(busy = true, message = null)
        try {
            // Push current account before leaving so nothing is lost.
            runCatching { pushNow() }
            auth?.signOut()
            runCatching {
                credentials.clearCredentialState(ClearCredentialStateRequest())
            }
            repo.setBoundCloudUid(null)
            publishUser(null)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _state.value = _state.value.copy(busy = false)
        }
    }

    suspend fun syncNow(): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = auth?.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("not_signed_in"))
        _state.value = _state.value.copy(busy = true, message = null)
        try {
            bindAccountAndRestore(uid)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _state.value = _state.value.copy(busy = false)
        }
    }

    /**
     * Bind [uid]'s private cloud doc.
     * Same account / first login: merge local + cloud (all months; same month → newer wins).
     * Switching Google accounts: load that account only (never leak prior user's months).
     */
    private suspend fun bindAccountAndRestore(uid: String) {
        val firestore = db ?: error("no_firestore")
        val bound = repo.boundCloudUid.first()
        val snap = firestore.collection("users").document(uid)
            .collection("data").document("backup")
            .get()
            .await()
        val cloudJson = snap.getString("payload")
        val switchingUser = bound != null && bound != uid

        if (switchingUser) {
            if (!cloudJson.isNullOrBlank()) {
                repo.importCloudBackup(JSONObject(cloudJson))
            } else {
                repo.importCloudBackup(emptyBackupJson())
            }
            repo.setBoundCloudUid(uid)
            pushNow()
            return
        }

        val local = repo.exportCloudBackup()
        if (!cloudJson.isNullOrBlank()) {
            val merged = repo.mergeCloudBackups(local, JSONObject(cloudJson))
            repo.importCloudBackup(merged)
        }
        // else: cloud empty → keep local months/settings as-is
        repo.setBoundCloudUid(uid)
        pushNow()
    }

    private fun emptyBackupJson(): JSONObject {
        val now = MonthKey.current()
        val months = JSONArray().put(
            JSONObject().put("y", now.year).put("m", now.month),
        )
        val settings = JSONObject()
            .put("employeeName", PaySettings().employeeName)
            .put("employeeNameKana", "")
            .put("salaryEnabled", false)
            .put("overtimeEnabled", PaySettings().overtimeEnabled)
            .put("flagEnabled", false)
            .put("dailyWageYen", 0L)
            .put("overtimeHourYen", 0L)
            .put("flagBonusYen", 0L)
            .put("monthlyDeductionYen", 0L)
            .put("flagLabelOn", "")
            .put("flagLabelOff", "")
            .put("language", AppLanguage.VI.code)
            .put("sheetLanguage", AppLanguage.JA.code)
            .put("sheetTitleCustom", "")
            .put("setupDone", true)
        return JSONObject()
            .put("v", 2)
            .put("updatedAt", 1L)
            .put("settings", settings)
            .put("months", months)
            .put("entries", JSONObject())
            .put("monthTs", JSONObject())
    }

    private fun schedulePush() {
        pushJob?.cancel()
        pushJob = scope.launch {
            delay(1_500)
            runCatching { pushNow() }
        }
    }

    /** Immediate upload of current local data (e.g. Keep on main screen). */
    suspend fun flushPushNow(): Result<Unit> = withContext(Dispatchers.IO) {
        if (auth?.currentUser == null) return@withContext Result.success(Unit)
        pushJob?.cancel()
        try {
            pushNow()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun pushNow() {
        val user = auth?.currentUser ?: return
        val firestore = db ?: return
        val payload = repo.exportCloudBackup()
        val updatedAt = payload.optLong("updatedAt", System.currentTimeMillis())
        firestore.collection("users").document(user.uid)
            .collection("data").document("backup")
            .set(
                mapOf(
                    "payload" to payload.toString(),
                    "updatedAt" to updatedAt,
                    "email" to (user.email ?: ""),
                ),
                SetOptions.merge(),
            )
            .await()
        repo.setBoundCloudUid(user.uid)
    }

    fun setMessage(msg: String?) {
        _state.value = _state.value.copy(message = msg)
    }
}
