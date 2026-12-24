package com.helpcrunch.demo.application

import androidx.multidex.MultiDexApplication
import com.helpcrunch.library.core.HelpCrunch

class App : MultiDexApplication() {
    override fun onCreate() {
        super.onCreate()

        // Pass the user who is signed in to your app here on every launch. Without one getUser() is null,
        // but the chat keeps the session of the previous user until you call HelpCrunch.logout()
        HelpCrunch.initialize(
            organization = ORGANIZATION,
            appId = APP_ID
        )
    }

    private companion object {
        /** The subdomain of your-organization.helpcrunch.com */
        const val ORGANIZATION = ""

        /**
         * The UUID of your Android channel. In HelpCrunch, open
         * Settings → Channels → Android APPs → your app → Installation
         */
        const val APP_ID = ""
    }
}
