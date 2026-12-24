<a href="https://helpcrunch.com/"><p align="center"><img alt="flow" width="600" src="https://helpcrunch.com/img/layout/menu/logo.svg"></p></a>

<p align=center>
<img alt="Platform" src="https://img.shields.io/badge/platforms-Android-green.svg" />
<img alt="Languages" src="https://img.shields.io/badge/languages-Kotlin-F18E33.svg" />
<a href="https://www.apache.org/licenses/LICENSE-2.0.html"><img alt="Apache License" src="http://img.shields.io/badge/license-APACHE2-blue.svg?style=flat" /></a>
</p>

### HelpCrunch Android SDK Demo

The demo app of the HelpCrunch Android SDK 4.0: live chat, the Knowledge Base and push notifications
in your app. The chat is the same widget your customers see on your site.

> [!IMPORTANT]
> SDK 4.0 is a required security update. If your app uses SDK 3.x or earlier, update the SDK and
> release a new version of your app by February 1, 2027. After this date, some chat features may stop
> working in app versions with an older SDK. See [Migration from 3.x](#migration-from-3x) and
> [why this update is required](https://docs.helpcrunch.com/en/chat-widget-sdk/migrate-to-new-sdks).

This SDK can be added to **Android**, **Flutter**, **Apache Cordova** or **React Native** projects
to start a live chat from a mobile application.

## Changelog

The changelog is available [here](CHANGELOG.md)

## Contents

- [Requirements](#requirements)
- [Gradle](#gradle)
- [Demo Installation](#demo-installation)
- [Firebase Setup](#firebase-setup-for-push-notifications)
- [Simple flow](#simple-flow)
- [Migration from 3.x](#migration-from-3x)
- [Troubleshooting](#troubleshooting)
- [R8 / Proguard](#r8--proguard)
- [Documentation](#documentation)
- [License](#license)

## Requirements

- Android 7.0 (API 24) or newer
- `compileSdk` 36 or newer
- Android Gradle Plugin 8.9.1 or newer
- Kotlin 2.3 or newer, if your app is written in Kotlin
- `firebase-messaging` 25.0.0 or newer: the SDK includes it. If your app uses an older Firebase BoM,
  update the BoM to a version that includes it
- Java 11 or newer as the compile target
- An up-to-date Android System WebView on the device: the chat is a web widget shown in a WebView

## Gradle

The SDK is published to Maven Central. Make sure both repositories are in your
`settings.gradle`:

```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Add the dependency to your app's `build.gradle`:

```gradle
implementation 'com.helpcrunch:chat-sdk:4.0.0'
```

If your app does not target Java 11 or newer yet, enable it:

```gradle
android {
    //...
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
}
```

## Demo Installation

1. Clone or download the repository
2. Open it in Android Studio and wait for the Gradle sync to finish
3. Set your `ORGANIZATION` and `APP_ID` in
   [App.kt](app/src/main/java/com/helpcrunch/demo/application/App.kt). The organization is the
   subdomain of `your-organization.helpcrunch.com`, and the app ID is the UUID of your Android
   channel. Both are in the Android Initialization Code: in HelpCrunch, open
   Settings → Channels → Android APPs → your app → Installation
4. Add your `google-services.json` file to the `app/` folder (optional, only if you want to have
   push notifications)
5. Run the `app` configuration on a device or an emulator

## Firebase Setup (for Push Notifications)

To enable push notifications, you need to:

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add your Android app to the Firebase project. The package name of the demo is
   `com.helpcrunch.demo`
3. Download the `google-services.json` file and place it in the `app/` folder of your project
4. Apply the `com.google.gms.google-services` Gradle plugin in your app module
5. In the Firebase console, open Project settings → Service accounts and generate a new private key.
   In HelpCrunch, open Settings → Channels → Android APPs → your app → Installation, add the file to
   Google Service Account Key (.JSON) and click Apply. This file is a secret: never put it in your app
   or repository
6. Ask the user to allow notifications. Android 13 and newer need it:

```kotlin
HelpCrunch.registerForRemoteNotifications()
```

The SDK includes `firebase-messaging` and handles its own messages. If your app has its own
`FirebaseMessagingService`, extend `HCFirebaseMessagingService` instead and call `super`, as
[MessagingService.kt](app/src/main/java/com/helpcrunch/demo/notifications/MessagingService.kt) does.

More details: [Push notifications](https://docs.helpcrunch.com/en/chat-widget-sdk/android-push-notifications).

## Simple flow

A. Initialize HelpCrunch by calling the following in the `onCreate()` method of your application

```kotlin
HelpCrunch.initialize(
    organization = "your-organization", // the subdomain of your-organization.helpcrunch.com
    appId = "00000000-0000-0000-0000-000000000000" // the UUID of your Android channel
)
```

you can also pass the user and the options

```kotlin
val user = HCUser.Builder()
    .withUserId("42")
    .withName("Test User")
    .withEmail("test@example.com")
    .build()

val options = HCOptions.Builder()
    .setWidgetColor(Color.BLUE) // without it, the color of the widget settings
    .setChatViewType(HCChatViewType.KB_FIRST) // without it, the setting of your account
    .build()

HelpCrunch.initialize(ORGANIZATION, APP_ID, user, options)
```

B. Sign the user in, change their data and sign them out

```kotlin
HelpCrunch.userAuth(user) // the user signs in to your app. The user ID is required
HelpCrunch.updateUser(user) // changes the fields of the current user
HelpCrunch.updateUserData(mapOf("plan" to "team")) // changes only the custom data
HelpCrunch.logout() // the user signs out
```

All fields of `updateUser` are optional:

```kotlin
val user = HCUser.Builder()
    .withName("username")
    .withEmail("user@example.com")
    .withPhone("+10000000000")
    .withCompany("company")
    .withCustomData(mapOf("plan" to "pro", "seats" to 5))
    .build()
```

Add each key of the custom data in HelpCrunch first: Settings → Contacts → Custom attributes.

To protect your users' conversations, sign the user on your server and pass the signature with
`withSignature`. Never put the secret key into your app. See
[Identify users](https://docs.helpcrunch.com/en/chat-widget-sdk/android-identify-users).

C. Open the chat or a Knowledge Base article

```kotlin
HelpCrunch.openChat()
HelpCrunch.openKBArticle(articleId = 123, lang = "en") // the language is optional
```

With Jetpack Compose you can show the chat inside your own UI instead, for example in a tab

```kotlin
@Composable
fun SupportTab(onClose: () -> Unit) {
    HelpCrunchChat(modifier = Modifier.fillMaxSize().imePadding(), onClose = onClose)
}
```

D. Send a message as the user. Each call starts a new conversation

```kotlin
HelpCrunch.sendUserMessage("I can't sign in", object : Callback<String?>() {
    override fun onSuccess(result: String?) {
        // The message is sent
    }

    override fun onError(error: HCError) {
        Log.e("HelpCrunch", error.toString())
    }
})
```

E. Listen to the events and the state of the SDK

```kotlin
val eventListener = HelpCrunch.EventListener { event, data ->
    if (event == HelpCrunch.Event.ON_NEW_UNREAD_CHAT) {
        updateBadge(data[HelpCrunch.UNREAD_CHATS] as? Int ?: 0)
    }
}
val stateListener = HelpCrunch.StateListener { state -> /* LOADING, READY, ERROR, ... */ }

HelpCrunch.addEventListener(eventListener)
HelpCrunch.addStateListener(stateListener)

// Keep the references: only the same object is removed
HelpCrunch.removeEventListener(eventListener)
HelpCrunch.removeStateListener(stateListener)
```

## Migration from 3.x

The full guide: [Migrate to Android SDK 4.0](https://docs.helpcrunch.com/en/chat-widget-sdk/android-migrate). In short:

- Keep your Android channel in HelpCrunch and pass the same user IDs, so that signed-in users see
  their previous chats.
- Initialize the SDK with the organization and the UUID of your Android channel. The numeric app ID
  and the secret are not used any more: remove the secret from your app.
- Raise `minSdk` to 24.
- Call `logout` when the user signs out of your app. `initialize` without a user keeps the session of
  the previous one.
- Override `onError(error: HCError)` in your callbacks instead of `onError(message: String)`.
- Listen to events with `addEventListener` and `addStateListener` instead of `LocalBroadcastManager`.
- Read the unread count of `ON_NEW_UNREAD_CHAT` as an `Int` under `HelpCrunch.UNREAD_CHATS`. In 3.x it
  was text.
- If your app uses libraries that came with SDK 3.x, such as Material Components, Gson, Retrofit or
  Koin, add them to your app's dependencies.
- If you added `HcAudioPlaybackService` to your `AndroidManifest.xml`, remove it. Remove the
  `FOREGROUND_SERVICE_MEDIA_PLAYBACK` permission too, unless your app uses it itself.
- Set the look, the texts and the pre-chat form of the chat in HelpCrunch: Settings → Channels →
  Android APPs → your app. The themes and `hc_*` resources of 3.x do not change the chat any more.
- You can remove the JitPack repository if only HelpCrunch needed it.

| 3.x                                       | 4.0                                       |
|-------------------------------------------|-------------------------------------------|
| `initialize(organization, appId, secret)` | `initialize(organization, appId: String)` |
| `showChatScreen`                          | `openChat`                                |
| `showKbScreen(articleUrl)`                | `openKBArticle(articleId, lang)`          |
| `sendMessage`                             | `sendUserMessage`                         |
| `getUnreadChatsCount`                     | `getUnreadChatsNumber`                    |
| `forceUpdateUser`                         | `userAuth`                                |
| `HCOptions.Builder.setLocale`             | `HCOptions.Builder.setLocalization`       |
| `HCTheme.mainColor`                       | `HCOptions.Builder.setWidgetColor`        |
| `Event.SCREEN_OPENED`, `SCREEN_CLOSED`    | `Event.ON_CHAT_OPEN`, `ON_CHAT_CLOSE`     |
| `Event.ON_UNREAD_COUNT_CHANGED`           | `Event.ON_NEW_UNREAD_CHAT`                |
| `State.ERROR_BLOCKED_USER`                | `State.CONTACT_BLOCKED`                   |
| `State.ERROR_INITIALIZATION`              | `State.ERROR`                             |
| `State.ERROR_UNKNOWN`                     | `State.ERROR`                             |
| `RemoteMessage.isHelpCrunchMessage()`     | `isHelpCrunchNotification()`              |

See the [changelog](CHANGELOG.md) for all breaking changes.

## Troubleshooting

### The state is `ERROR`

`HelpCrunch.getLastError()` tells why. For `InvalidConfiguration` check the organization and the
UUID of the Android channel. `WidgetDisabled` means that the widget is turned off in HelpCrunch, and
`ChannelNotFound` that there is no such Android channel. If the reason mentions
System WebView or `WEB_MESSAGE_LISTENER`, update Android System WebView on the device.

`NetworkUnavailable`, `LoadFailed` and `Timeout` mean that the chat could not load. The SDK can retry
after a temporary problem. If `LoadFailed` stays, update Android System WebView on the device.

### No notifications on Android 13 and newer

Call `HelpCrunch.registerForRemoteNotifications()`: Android shows no notifications until the user
allows them.

Other problems: [Troubleshooting](https://docs.helpcrunch.com/en/chat-widget-sdk/android-troubleshooting).

## R8 / Proguard

HelpCrunch SDK is fully compatible with R8 out of the box and doesn't require adding any extra
rules.

## Documentation

- [Get started](https://docs.helpcrunch.com/en/chat-widget-sdk/android-get-started)
- [Identify users](https://docs.helpcrunch.com/en/chat-widget-sdk/android-identify-users)
- [Open the chat and the Knowledge Base](https://docs.helpcrunch.com/en/chat-widget-sdk/android-open-chat-and-knowledge-base)
- [Push notifications](https://docs.helpcrunch.com/en/chat-widget-sdk/android-push-notifications)
- [Listen to events](https://docs.helpcrunch.com/en/chat-widget-sdk/android-listen-to-events)
- [Appearance and language](https://docs.helpcrunch.com/en/chat-widget-sdk/android-appearance-and-language)
- [Migrate to Android SDK 4.0](https://docs.helpcrunch.com/en/chat-widget-sdk/android-migrate)
- [Reference: every method, event and error code](https://docs.helpcrunch.com/en/chat-widget-sdk/android-reference)

## License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details
