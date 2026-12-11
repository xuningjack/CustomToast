package com.example.android_custom_toast.toast

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.annotation.StringRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class ToastMessage(
    val id: Long,
    val text: String,
)

/**
 * Shows a custom toast inside the current activity window.
 *
 * [android.widget.Toast.setView] is deprecated as of API 30. From API 31, an app that
 * targets Android 12 or higher cannot supply its own toast view: the system replaces it
 * with the standard text template, and custom toasts from the background are blocked.
 * This object keeps the message in [current]. [CustomToastHost] draws the card, so the
 * rounded background, padding, and centered text stay the same from Android 8 through 17.
 *
 * Call [init] from [android.app.Application.onCreate] before the first [show].
 * A later [show] replaces the visible message and restarts its timer. Calls are posted
 * to the main thread.
 */
object CustomToast {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _current = MutableStateFlow<ToastMessage?>(null)

    internal val current: StateFlow<ToastMessage?> = _current.asStateFlow()

    @Volatile
    private var appContext: Context? = null
    private var nextId = 0L
    private var dismissCallback: Runnable? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun show(message: CharSequence, duration: ToastDuration) {
        if (message.isBlank()) return
        val text = message.toString()
        onMain { present(text, duration) }
    }

    fun show(message: CharSequence, length: Int) {
        show(message, ToastDuration.fromPlatform(length))
    }

    fun show(@StringRes messageId: Int, duration: ToastDuration) {
        show(context().getString(messageId), duration)
    }

    fun show(@StringRes messageId: Int, length: Int) {
        show(messageId, ToastDuration.fromPlatform(length))
    }

    fun dismiss() {
        onMain { clear(expectedId = null) }
    }

    private fun present(text: String, duration: ToastDuration) {
        val message = ToastMessage(id = nextId++, text = text)
        _current.value = message
        dismissCallback?.let(mainHandler::removeCallbacks)
        val callback = Runnable { clear(expectedId = message.id) }
        dismissCallback = callback
        mainHandler.postDelayed(callback, duration.millis)
    }

    private fun clear(expectedId: Long?) {
        val visible = _current.value
        if (expectedId != null && visible?.id != expectedId) return
        dismissCallback?.let(mainHandler::removeCallbacks)
        dismissCallback = null
        _current.value = null
    }

    private fun onMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun context(): Context {
        return appContext ?: error(
            "CustomToast.init(context) must be called from Application.onCreate().",
        )
    }
}
