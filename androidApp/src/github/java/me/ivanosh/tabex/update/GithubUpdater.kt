package me.ivanosh.tabex.update

import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import android.util.Log
import androidx.core.content.edit
import androidx.core.content.pm.PackageInfoCompat
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.ivanosh.tabex.BuildConfig

/**
 * Проверяет GitHub Releases репозитория [BuildConfig.UPDATE_REPO], скачивает APK,
 * сверяет SHA-256 из API и отдаёт файл системному установщику.
 * Единственный сетевой код приложения; в сборке `fdroid` его нет.
 */
class GithubUpdater(private val app: Application) : AppUpdater {
    private val prefs = app.getSharedPreferences("updates", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val updatesDir = File(app.cacheDir, "updates")
    private var job: Job? = null
    private var downloaded: File? = null

    private val mutableState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    override val state: StateFlow<UpdateState> = mutableState.asStateFlow()

    private val mutableAutoCheck = MutableStateFlow(prefs.getBoolean(KEY_AUTO_CHECK, true))
    override val autoCheck: StateFlow<Boolean> = mutableAutoCheck.asStateFlow()

    init {
        // APK прошлого обновления больше не нужен: либо он установлен, либо установку бросили.
        scope.launch(Dispatchers.IO) { updatesDir.deleteRecursively() }
    }

    override fun setAutoCheck(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_AUTO_CHECK, enabled) }
        mutableAutoCheck.value = enabled
    }

    override fun checkIfDue() {
        if (!autoCheck.value || job?.isActive == true || state.value != UpdateState.Idle) return
        if (!UpdateResolver.isCheckDue(prefs.getLong(KEY_LAST_CHECK, 0), System.currentTimeMillis())) return
        check(manual = false)
    }

    override fun checkNow() {
        if (state.value is UpdateState.Downloading || state.value == UpdateState.Installing) return
        job?.cancel()
        check(manual = true)
    }

    private fun check(manual: Boolean) {
        if (manual) mutableState.value = UpdateState.Checking
        job = scope.launch {
            val update = try {
                withContext(Dispatchers.IO) {
                    UpdateResolver.pick(BuildConfig.VERSION_NAME, UpdateResolver.parseReleases(fetchReleases()))
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Log.w(TAG, "Update check failed", e)
                mutableState.value = if (manual) UpdateState.Failed else UpdateState.Idle
                return@launch
            }
            prefs.edit { putLong(KEY_LAST_CHECK, System.currentTimeMillis()) }
            mutableState.value = when {
                update == null -> if (manual) UpdateState.UpToDate else UpdateState.Idle
                !manual && prefs.getString(KEY_POSTPONED, null) == update.version -> UpdateState.Idle
                else -> UpdateState.Available(update)
            }
        }
    }

    override fun install(update: AvailableUpdate) {
        job?.cancel()
        mutableState.value = UpdateState.Downloading(update, 0f)
        job = scope.launch {
            val file = try {
                withContext(Dispatchers.IO) {
                    download(update) { mutableState.value = UpdateState.Downloading(update, it) }
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Log.w(TAG, "Update download failed", e)
                mutableState.value = UpdateState.Failed
                return@launch
            }
            downloaded = file
            installOrAskPermission(update)
        }
    }

    override fun postpone(update: AvailableUpdate) {
        prefs.edit { putString(KEY_POSTPONED, update.version) }
        mutableState.value = UpdateState.Idle
    }

    override fun onResume() {
        val current = state.value
        if (current is UpdateState.NeedsInstallPermission && app.packageManager.canRequestPackageInstalls()) {
            installOrAskPermission(current.update)
        }
    }

    override fun dismiss() {
        when (state.value) {
            is UpdateState.Downloading, UpdateState.Installing -> Unit
            else -> mutableState.value = UpdateState.Idle
        }
    }

    /** Результат системной установки, см. [InstallStatusReceiver]. */
    internal fun onInstallFinished(status: Int) {
        mutableState.value = when (status) {
            PackageInstaller.STATUS_SUCCESS, PackageInstaller.STATUS_FAILURE_ABORTED -> UpdateState.Idle
            else -> UpdateState.Failed
        }
    }

    private fun installOrAskPermission(update: AvailableUpdate) {
        val file = downloaded ?: run {
            mutableState.value = UpdateState.Available(update)
            return
        }
        if (!app.packageManager.canRequestPackageInstalls()) {
            mutableState.value = UpdateState.NeedsInstallPermission(update)
            return
        }
        mutableState.value = UpdateState.Installing
        scope.launch {
            try {
                withContext(Dispatchers.IO) { commitSession(file) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                Log.w(TAG, "Update install failed", e)
                mutableState.value = UpdateState.Failed
            }
        }
    }

    private fun fetchReleases(): String {
        val connection = open(
            "https://api.github.com/repos/${BuildConfig.UPDATE_REPO}/releases?per_page=10",
            accept = "application/vnd.github+json"
        )
        return try {
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun download(update: AvailableUpdate, onProgress: (Float?) -> Unit): File {
        updatesDir.deleteRecursively()
        updatesDir.mkdirs()
        val file = File(updatesDir, "update.apk")
        val connection = open(update.apkUrl)
        val digest = MessageDigest.getInstance("SHA-256")
        try {
            val total = connection.contentLengthLong.takeIf { it > 0 } ?: update.apkSize.takeIf { it > 0 }
            var read = 0L
            var lastPercent = -1
            connection.inputStream.use { input ->
                file.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        output.write(buffer, 0, n)
                        digest.update(buffer, 0, n)
                        read += n
                        val percent = total?.let { (read * 100 / it).toInt() } ?: -1
                        if (percent != lastPercent) {
                            lastPercent = percent
                            onProgress(total?.let { read.toFloat() / it })
                        }
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        if (update.sha256 != null && update.sha256 != actual) {
            file.delete()
            throw IOException("SHA-256 mismatch")
        }
        verifyArchive(file)
        return file
    }

    /** Внутри то же приложение и версия новее — иначе даже не предлагаем установку. */
    private fun verifyArchive(file: File) {
        val pm = app.packageManager
        val archive = pm.getPackageArchiveInfo(file.path, 0) ?: throw IOException("Not an APK")
        val installed = pm.getPackageInfo(app.packageName, 0)
        if (archive.packageName != app.packageName ||
            PackageInfoCompat.getLongVersionCode(archive) <= PackageInfoCompat.getLongVersionCode(installed)
        ) {
            file.delete()
            throw IOException("Unexpected package ${archive.packageName}")
        }
    }

    private fun commitSession(file: File) {
        val installer = app.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
            setAppPackageName(app.packageName)
            setSize(file.length())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                // Если приложение уже ставилось этим же апдейтером, Android 12+ обновит его без лишнего диалога.
                setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_NOT_REQUIRED)
            }
        }
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            session.openWrite("base.apk", 0, file.length()).use { out ->
                file.inputStream().use { it.copyTo(out) }
                session.fsync(out)
            }
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
            val callback = PendingIntent.getBroadcast(app, sessionId, Intent(app, InstallStatusReceiver::class.java), flags)
            session.commit(callback.intentSender)
        }
    }

    /** Все заголовки ставятся до `responseCode`: после него соединение уже открыто. */
    private fun open(url: String, accept: String? = null): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", "CytisineTracker/${BuildConfig.VERSION_NAME} (Android)")
        if (accept != null) connection.setRequestProperty("Accept", accept)
        val code = connection.responseCode
        if (code != HttpURLConnection.HTTP_OK) {
            connection.disconnect()
            throw IOException("HTTP $code for $url")
        }
        return connection
    }

    private companion object {
        const val TAG = "GithubUpdater"
        const val KEY_AUTO_CHECK = "auto_check"
        const val KEY_LAST_CHECK = "last_check"
        const val KEY_POSTPONED = "postponed_version"
    }
}
