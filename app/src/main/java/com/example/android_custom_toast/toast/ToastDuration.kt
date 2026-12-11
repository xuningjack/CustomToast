package com.example.android_custom_toast.toast

import android.widget.Toast

/**
 * How long a custom toast stays on screen.
 *
 * The millisecond values match the platform toast delays: 2 seconds for
 * [android.widget.Toast.LENGTH_SHORT] and 3.5 seconds for [android.widget.Toast.LENGTH_LONG].
 */
enum class ToastDuration(val millis: Long) {
    Short(2_000L),
    Long(3_500L),
    ;

    companion object {
        fun fromPlatform(length: Int): ToastDuration {
            return if (length == Toast.LENGTH_LONG) Long else Short
        }
    }
}
