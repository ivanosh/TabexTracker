package me.ivanosh.tabex.update

import kotlinx.coroutines.flow.StateFlow

/**
 * Самообновление из GitHub Releases. Есть только во flavor `github`;
 * в `fdroid` фабрика [createUpdater] возвращает `null` — там нет ни сети, ни апдейтера
 * (политика F-Droid запрещает обновляться в обход его репозитория).
 */
interface AppUpdater {
    val state: StateFlow<UpdateState>

    /** Проверять ли обновления автоматически при запуске (не чаще раза в сутки). */
    val autoCheck: StateFlow<Boolean>

    fun setAutoCheck(enabled: Boolean)

    /** Фоновая проверка при запуске: только если включена и пора. */
    fun checkIfDue()

    /** Проверка по кнопке: показывает и «у вас последняя версия», и ошибки. */
    fun checkNow()

    /** Скачать и поставить найденное обновление. */
    fun install(update: AvailableUpdate)

    /** «Позже»: эту версию больше не предлагать автоматически. */
    fun postpone(update: AvailableUpdate)

    /** Пользователь вернулся из системных настроек — повторить установку, если разрешение дали. */
    fun onResume()

    /** Закрыть сообщение (ошибка, «последняя версия»). */
    fun dismiss()
}

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val update: AvailableUpdate) : UpdateState

    /** [progress] от 0 до 1; `null`, если размер неизвестен. */
    data class Downloading(val update: AvailableUpdate, val progress: Float?) : UpdateState

    /** Нужно разрешение «Установка неизвестных приложений». */
    data class NeedsInstallPermission(val update: AvailableUpdate) : UpdateState

    /** APK передан системному установщику. */
    data object Installing : UpdateState
    data object Failed : UpdateState
}
