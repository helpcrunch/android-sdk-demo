package com.helpcrunch.demo.notifications

import android.util.Log
import com.google.firebase.messaging.RemoteMessage
import com.helpcrunch.library.core.HCFirebaseMessagingService
import com.helpcrunch.library.core.isHelpCrunchNotification

/**
 * An example of an app with its own messaging service. Firebase sends every message to one service,
 * so yours has to extend the HelpCrunch one and call super.
 *
 * An app without a messaging service of its own doesn't need this class: the SDK handles its pushes itself.
 */
class MessagingService : HCFirebaseMessagingService() {
    override fun onNewToken(token: String) {
        // Gives the token to HelpCrunch
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // Shows the HelpCrunch notifications
        super.onMessageReceived(remoteMessage)

        if (remoteMessage.isHelpCrunchNotification().not()) {
            // Handle your own messages here
            Log.i("MessagingService", "I can handle a message here")
        }
    }
}
