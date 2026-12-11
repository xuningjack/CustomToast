package com.example.android_custom_toast

import android.app.Application
import com.example.android_custom_toast.toast.CustomToast

class CustomToastApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CustomToast.init(this)
    }
}
