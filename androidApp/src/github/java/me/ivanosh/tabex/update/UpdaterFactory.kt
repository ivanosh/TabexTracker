package me.ivanosh.tabex.update

import android.app.Application
import me.ivanosh.tabex.BuildConfig

/**
 * Debug-сборка (`me.ivanosh.tabex.debug`) не может обновиться релизным APK с другим
 * package name, поэтому апдейтер в ней выключен.
 */
fun createUpdater(app: Application): AppUpdater? = if (BuildConfig.DEBUG) null else GithubUpdater(app)
