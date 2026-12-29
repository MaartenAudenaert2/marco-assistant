package com.openclaw.assistant.utils

/** Stand-ins for Firebase in this build: nothing is collected or sent. */
object NoCrashReporting {
    fun getInstance() = this
    fun recordException(error: Throwable) = Unit
    fun setCustomKey(key: String, value: Int) = Unit
    fun setCustomKey(key: String, value: Boolean) = Unit
}

object NoFirebaseApp {
    fun initializeApp(context: android.content.Context) = Unit
}
