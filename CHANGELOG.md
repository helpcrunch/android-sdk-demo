# Changelog
## v4.0.0 (23/12/2026)

The chat is now the HelpCrunch web widget shown in a WebView, so it looks and works as on your site.
Methods, events and error codes have the names of the web widget's
[JS API](https://docs.helpcrunch.com/en/chat-widget-sdk/web-reference). For a short list of steps, see
[Migration from 3.x](README.md#migration-from-3x).

* Added `addEventListener` and `addStateListener`
* Added `openChatById`, `openKBArticle`, `typeUserMessage`, `updateUserData`,
  `sendProactiveChatAutoMessage`
* Added `setLocalization`, `setKnowledgeBaseLocalization`, `setWidgetColor`, `setWidgetLogo`,
  `setChatViewType`, `setOperatingHours`, `setRtlDirection`, `muteNotificationSound`
* Added `registerForRemoteNotifications` and `setPushToken`
* Added `getLastError`: why the state is `ERROR`
* Added `HCUser.Builder.withSignature` for organizations with user authentication
* Added the `HelpCrunchChat` composable, to show the chat inside your own Jetpack Compose UI
* Added the events `ON_CUSTOMER_MESSAGE`, `ON_AGENT_MESSAGE`, `ON_PRE_CHAT_FORM_SUBMIT` and
  `ON_CONTACT_BLOCKED`
* Updated [third-party libraries](DEPENDENCY_LIST.md)

### BREAKING CHANGES:

- `initialize` takes the organization and the UUID of your Android channel. The numeric app ID and
  the secret are not used any more
- `minSdk` is 24. The device needs an up-to-date Android System WebView (version 100 or newer);
  otherwise the state is `ERROR`
- The app needs `compileSdk` 36, Android Gradle Plugin 8.9.1 and, if it is written in Kotlin,
  Kotlin 2.3 or newer
- `Callback.onError` gets an `HCError` with a `code` instead of a text. The `ERROR_*` text constants
  are removed
- The local broadcasts `HelpCrunch.EVENTS` and `HelpCrunch.STATE` are removed. Use
  `addEventListener` and `addStateListener`
- `ON_NEW_UNREAD_CHAT` has the number of unread chats as an `Int`, and the value of
  `HelpCrunch.UNREAD_CHATS` is now `"unreadChats"`
- `sendUserMessage` starts a new conversation with each call: there is no `forceNewChat`
- `initialize` without a user keeps the session of the previous one. Call `logout` to end it
- `trackEvent` takes a name and a map of data: `trackEvent(name, mapOf("url" to url))`
- The chat's colors and texts come from the widget settings in HelpCrunch. The themes of the chat,
  the toolbar, the message area, the alerts and the pre-chat form are removed. Use
  `HCOptions.Builder.setWidgetColor` for the color. `HCTheme` keeps only the notification icon
- The pre-chat form is set up in HelpCrunch. `HCPreChatForm` is removed
- Overriding `hc_*` resources no longer customizes the chat
- SDK 3.x brought its libraries to your app, such as Material Components, AppCompat, Gson, Retrofit,
  OkHttp, Room, Coil and Koin. Now it does not. Add the ones you use to your app's dependencies
- The SDK does not need the JitPack repository any more
- The SDK's manifest no longer sets `android:allowBackup` and `android:networkSecurityConfig`, and no
  longer declares the permissions `FOREGROUND_SERVICE`, `ACCESS_DOWNLOAD_MANAGER` and
  `com.google.android.c2dm.permission.RECEIVE`. If your app relied on them, declare them yourself
- Removed without a replacement: `getChatUrl`, `koinApp`, `State.HIDDEN`, `Screen`, `FileExtension`,
  `HCOptions.Builder.setMimeTypes` and `setArticlesLocalizedPreviewEnabled`,
  `HcMessageReplyReceiver`, `HcNotificationResultReceiver`, and `firedTriggers`, `firstSeen`,
  `referrer`, `source`, `blocked` and `serverId` of `HCUser`
- Removed the events `FIRST_MESSAGE`, `CHAT_CREATED`, `MESSAGE_SENDING` and `ON_IMAGE_URL`. Use
  `ON_CUSTOMER_MESSAGE` or the callback of `sendUserMessage`

Renamed:

| 3.x                                       | 4.0                                                 |
|-------------------------------------------|-----------------------------------------------------|
| `showChatScreen`                          | `openChat`                                          |
| `showKbScreen(articleUrl)`                | `openKBArticle(articleId, lang)`                    |
| `sendMessage(text, forceNewChat)`         | `sendUserMessage(text)`                             |
| `getUnreadChatsCount`                     | `getUnreadChatsNumber`                              |
| `forceUpdateUser`                         | `userAuth`                                          |
| `isChatsListVisible`                      | `isChatVisible`                                     |
| `HCOptions.Builder.setLocale`             | `setLocalization`                                   |
| `HcChatViewType`                          | `HCChatViewType`                                    |
| `Event.SCREEN_OPENED`, `SCREEN_CLOSED`    | `Event.ON_CHAT_OPEN`, `ON_CHAT_CLOSE`               |
| `Event.ON_UNREAD_COUNT_CHANGED`           | `Event.ON_NEW_UNREAD_CHAT`                          |
| `State.ERROR_BLOCKED_USER`                | `State.CONTACT_BLOCKED`                             |
| `State.ERROR_INITIALIZATION`, `ERROR_UNKNOWN` | `State.ERROR`                                   |
| `RemoteMessage.isHelpCrunchMessage()`     | `isHelpCrunchNotification()`                        |

---

## v3.5.1 (23/10/2026)

* Bug fixes and other improvements

---

## v3.5.0 (18/10/2026)

* Added `HCOptions.Builder.setKnowledgeBaseLocalization(locale)` to force the Knowledge Base
  language independently of `setLocale()`
* Added support for files inside message content
* `FOREGROUND_SERVICE_MEDIA_PLAYBACK` permission is now optional: by default audio messages are
  played in-process. To keep audio playing in the background with a media notification, see
  [Background audio playback](README.md#background-audio-playback-optional)
* Updated `compileSdk` to 37
* Updated ProGuard rules
* Bug fixes and other improvements

### BREAKING CHANGES:

- Removed the deprecated legacy theme API (`com.helpcrunch.library.core.options.design.HCTheme`
  and `HCOptions.Builder.setTheme(HCTheme)` that used it). Use
  `com.helpcrunch.library.core.options.theme.HCTheme` instead.

---

#### Bug Fixes:

- Fixed incorrect deep-link handling (custom schemes, `tel:`, `mailto:` etc.); a message is shown
  if no application can open the link
- Fixed message content parsing

---

## v3.4.9 (04/09/2026)

* Bug fixes and other improvements

---

#### Bug Fixes:

- Fixed ANR on SDK start
- Fixed ANR when invoking the file picker.

---

## v3.4.8 (05/03/2026)

* Bug fixes and other improvements

### BREAKING CHANGES:
This library now uses Java 11 bytecode, so you will need to enable it in your project as well:

```gradle
android {
    //...
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_11
        targetCompatibility JavaVersion.VERSION_11
    }
    kotlin {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }
    }
}
```
---

## v3.4.6 (31/07/2025)

* Bug fixes and other improvements

---

#### Bug Fixes:

- [#104](https://github.com/helpcrunch/android-sdk-demo/issues/104) IllegalStateException: State
  is 'DESTROYED' and cannot be moved to STARTED
- [#103](https://github.com/helpcrunch/android-sdk-demo/issues/103) IllegalStateException: State
  is 'DESTROYED' and cannot be moved to STARTED

---

## v3.4.6 (04/06/2025)

* Added edge-to-edge and targetSdkVersion 35 support
* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

#### Bug Fixes:

- [#99](https://github.com/helpcrunch/android-sdk-demo/issues/99) IllegalStateException: Couldn't
  read row 0, col -1 from CursorWindow
- [#98](https://github.com/helpcrunch/android-sdk-demo/issues/98) NullPointerException in
  HcChatsListFragment
- [#97](https://github.com/helpcrunch/android-sdk-demo/issues/97) IllegalStateException: Fragment
  MediaPickerBottomSheet not attached to a context.

---

## v3.4.5 (09/03/2025)

* Added AI bot support
* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

#### Bug Fixes:

- ANR on Android 13
- WhatsApp sharing doesn't work

---

## v3.4.4 (05/02/2025)

* Updated `showKbScreen` function provides a seamless way to integrate a Knowledge Base into your
  app, improving user support and engagement. You can open KB urls within the SDK

```kotlin
// The URL of the article to be displayed
val url = "..."
// The SDK will try to apply the locale from the article URL
val forceApplyLocaleFromUrl = true
val optionsBuilder = HCOptions.Builder()
optionsBuilder.setChatViewType(HcChatViewType.KB_ONLY)

HelpCrunch.showKbScreen(
    articleUrl = url,
    forceApplyLocaleFromUrl = forceApplyLocaleFromUrl,
    options = optionsBuilder.build()
)
```

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.4.3 (25/01/2025)

* Added the ability to manually specify the SDK opening mode: chat only, Knowledge Base only, chat
  first, Knowledge Base first

```kotlin
 val chatViewType = HcChatViewType.CHAT_ONLY
// HcChatViewType.CHAT_FIRST
// HcChatViewType.KB_ONLY
// HcChatViewType.KB_FIRST
val optionsBuilder = HCOptions.Builder()
optionsBuilder.setChatViewType(chatViewType)
HelpCrunch.showChatScreen(optionsBuilder.build())
```

* Bug fixes and other improvements
* Updated [third-party libraries](DEPENDENCY_LIST.md)

---

## v3.4.2 (15/11/2024)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.4.1 (21/10/2024)

* Removed file read and write permissions to comply with
  new [Google Play's Photo and Video Permissions policy](https://support.google.com/googleplay/android-developer/answer/14115180#zippy=%2Chow-easy-is-it-to-integrate-the-photo-picker-into-my-app)

---

## v3.4.0 (07/10/2024)

* Improved socket performance
* Fixed errors related to launching SDK on devices without the Google Services
* Minor UI fixes
* Updated [third-party libraries](DEPENDENCY_LIST.md)

---

## v3.3.9 (10/07/2024)

* Added scale direction for chat rating
* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.3.8 (16/04/2024)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* `strings.xml` updates. Added new string:

```xml

<string name="hc_menu_copy_video_link">Copy video link</string><string
name="hc_menu_copy_image_link">Copy image link
</string><string name="hc_menu_copy_file_link">Copy file link</string><string
name="hc_menu_copy_article_link">Copy article link
</string><string name="hc_menu_copy_message">Copy message as text</string>

<string name="hc_download_file">Save to Downloads</string><string name="hc_download_image">Save to
Gallery
</string><string name="hc_download_loading_complete">Loading is complete 👌\nSaved to Downloads
folder
</string><string name="hc_download_image_saving_complete">Image saved to Gallery 👌</string><string
name="hc_saving_error">Unable to save file
</string>

<string name="hc_you_nominative">@string/hc_you</string><string name="hc_you_genitive">
@string/hc_you
</string><string name="hc_you_dative">@string/hc_you</string><string name="hc_you_accusative">
@string/hc_you
</string><string name="hc_you_ablative">@string/hc_you</string><string name="hc_you_local">
@string/hc_you
</string>

<string name="hc_tech_you_closed_chat">%s closed this conversation</string>

<string name="hc_attachment_story">Story</string>

```

* `strings.xml` updates. Removed string:

```xml

<string name="hc_all_photos">All Photos</string><string name="hc_all_videos">All Videos
</string><string name="hc_all_files">All Files</string>
```

* Added Ukrainian language support
* Bug fixes and other improvements

#### Bug Fixes:

- [#83](https://github.com/helpcrunch/android-sdk-demo/issues/83) Crash on 3.3.7
- [#80](https://github.com/helpcrunch/android-sdk-demo/issues/80) InflateException on inflating
  class com.goodayapps.widget.AvatarView
- [#78](https://github.com/helpcrunch/android-sdk-demo/issues/78) Fatal Exception:
  java.lang.NullPointerException in com.helpcrunch.library.ui.screens.chat.HcChatFragment

---

## v3.3.7 (13/03/2024)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.3.6 (06/02/2024)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.3.5 (07/10/2023)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

#### Bug Fixes:

- [#77](https://github.com/helpcrunch/android-sdk-demo/issues/77) NullPointerException: Attempt to
  invoke virtual method TimeData.a() on a null object reference

---

## v3.3.4 (07/10/2023)

* Bug fixes and other improvements

## v3.3.3 (06/10/2023)

* Bump up to `compileSdkVersion 34`
* `sendBroadcast` calls replaced with `LocalBroadcastManager.getInstance(this).sendBroadcast`
* Bug fixes and other improvements

---

## v3.3.1-v3.3.2 (05/03/2022)

* 5-stars rating added
* Added logic for chat creation threshold
* Third party libraries updated to latest versions
* `strings.xml` updates. Added new string:

```xml

<string name="hc_chat_rating_values_very_poor">Very poor</string><string
name="hc_chat_rating_values_good">Good
</string><string name="hc_error_conversation_limit">You\'ve reached the conversation limit.\nPlease,
try again later.
</string>

```

* `strings.xml` updates. Removed string:

```xml

<string name="hc_tech_chat_rated_poor">Poor</string><string name="hc_tech_chat_rated_average">
Average
</string><string name="hc_tech_chat_rated_great">Great</string>
```

* Bug fixes and other improvements

#### Bug Fixes:

- Fixed data loading bug for broadcast chats
- Fixed language change bug in
- [#71](https://github.com/helpcrunch/android-sdk-demo/issues/71) Back button click on Android 13
- [#75](https://github.com/helpcrunch/android-sdk-demo/issues/75) Not expose
  -flattenpackagehierarchy 'com.helpcrunch.library' to clients

---

## v3.3.0 (05/03/2022)

* Bump up to `minSdkVersion 21`
* Third party libraries updated to latest versions
* Added functionality for KB restrictions
* Demo migrated to Kotlin
* Added random color theme sample
* `strings.xml` updates. Added new string:

```xml

<string name="hc_password_hint">Password</string><string name="hckb_error_protected_by_password">The
knowledge base is protected by password
</string><string name="hckb_error_incorrect_password_title">Password is incorrect</string><string
name="hckb_error_access_denied">Access to knowledge base is prohibited
</string><string name="hckb_sign_in">Sign In</string>
```

---

## v3.3.0-rc.1 (05/02/2022)

* Bump up to `minSdkVersion 21`
* Third party libraries updated to latest versions
* Added functionality for KB restrictions
* Demo migrated to Kotlin
* Added random color theme sample

---

## v3.2.8 (26/04/2023)

### ⚠ Please note

> <p> The release <code>v3.2.8</code> is the last one that supports <code>Android API 19</code>. 
> <p> The next planned release <code>v3.3.0</code>, will support <code>Android API 21</code> and higher.
> <p> We are dropping support for older devices below <code>Android 5</code> and will update all dependencies to the latest versions available at the time of release.

---

* Bump up to `compileSdkVersion 33`
* File picker design was updated. Fixed issues with file picker on Android 13 (#69))
* `strings.xml` updates. Added new string:

```xml

<string name="hc_select_photo_video">Photos &amp; videos</string><string
name="hc_file_sending_error">Unable to send this file
</string><string name="hc_menu_item_view_gallery">View gallery</string><string
name="hc_menu_item_upload_file">Upload a file
</string>
```

* Bug fixes and other improvements

#### Bug Fixes:

- [#69](https://github.com/helpcrunch/android-sdk-demo/issues/69) Permissions on Android 13

## v3.2.7 (24/04/2023)

* Added the functionality of changing the language in the knowledge base
* Added the ability to set the chat color through the `int` color.
* `strings.xml` updates. Added new string:

```xml

<string name="hckb_missing_locale_message">This article isn’t translated into %s. You may choose
    another language:
</string>
```

* Bug fixes and other improvements

## v3.2.6 (04/11/2022)

* Bug fixes and other improvements

#### Bug Fixes:

- Fixed chat updates for broadcast chats
- Fixed messages text parser
- Fixed KB loading

---

## v3.2.4-v3.2.5 (20/09/2022)

* Bug fixes and other improvements

#### Bug Fixes:

- Fixed bug with small images in complex MM messages

---

## v3.2.3 (08/08/2022)

* Added chat-bot integration
* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

#### Bug Fixes:

- [#59](https://github.com/helpcrunch/android-sdk-demo/issues/59) Unable to get provider
  HelpCrunchInitProvider: Missing type parameter
- [#58](https://github.com/helpcrunch/android-sdk-demo/issues/58) NullPointerException
- [#57](https://github.com/helpcrunch/android-sdk-demo/issues/57) Missing type parameter.
- [#56](https://github.com/helpcrunch/android-sdk-demo/issues/56) Anonymous users created without
  details when using version 3.2.2, and replies are lost
- [#55](https://github.com/helpcrunch/android-sdk-demo/issues/55) Crash when using notifications and
  unread message counter
- [#49](https://github.com/helpcrunch/android-sdk-demo/issues/49) Not expose
  -flattenpackagehierarchy 'com.helpcrunch.library' to clients

---

## v3.2.2 (15/12/2021)

* Fixed wrong messages parsing
* Fixed UI small bugs

---

## v3.2.1 (07/12/2021)

* Added HTML messages support
* Fixed crash loading chat when opening from notifications
* Updated [localization example file](app/src/main/res/values/helpcrunch_strings.xml)
* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.2.0 (15/11/2021)

* Fixed bug with missing file messages
* Bug fixes and other improvements

---

## v3.1.9 (12/11/2021)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Default font changed to Google Sans
* Bug fixes and other improvements

---

## v3.1.8 (10/11/2021)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and other improvements

---

## v3.1.7 (22/10/2021)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and improvements

#### Bug Fixes:

- [#53](https://github.com/helpcrunch/android-sdk-demo/issues/53) IllegalStateException: Already
  resumed

---

## v3.1.6 (28/09/2021)

* Updated [third-party libraries](DEPENDENCY_LIST.md)
* Bug fixes and improvements

#### Bug Fixes:

- [#52](https://github.com/helpcrunch/android-sdk-demo/issues/52) SecurityException: Permission
  Denial (requires READ_EXTERNAL_STORAGE or grantUriPermission())
- [#51](https://github.com/helpcrunch/android-sdk-demo/issues/51) NullPointerException
- [#50](https://github.com/helpcrunch/android-sdk-demo/issues/50) NullPointerException

---

## v3.1.5 (27/07/2021)

* Updated third-party libraries
* Bug fixes and improvements

---

## v3.1.4 (11/06/2021)

* Added the ability to display the knowledge base inside the SDK

#### Bug Fixes:

- [#44](https://github.com/helpcrunch/android-sdk-demo/issues/44) CLEARTEXT communication to
  ucarecdn.com not permitted by network security policy
- [#43](https://github.com/helpcrunch/android-sdk-demo/issues/43) java.io.IOException:
  TOO_MANY_REGISTRATIONS
- [#39](https://github.com/helpcrunch/android-sdk-demo/issues/39) OutOfMemoryError
- [#48](https://github.com/helpcrunch/android-sdk-demo/issues/48) NullPointerException:
  view.findViewById(R.id.hc_progress_indicator) must not be null
- [#47](https://github.com/helpcrunch/android-sdk-demo/issues/47) IllegalStateException:
  FragmentManager is already executing transactions
- [#35](https://github.com/helpcrunch/android-sdk-demo/issues/35) IOException:
  SERVICE_NOT_AVAILABLE | AUTHENTICATION_FAILED | MISSING_INSTANCEID_SERVICE

---

## v3.1.2 - v.3.1.3 (12/05/2021)

* Bug fixes and improvements
* Fixed compatibility with OkHttp 4.x versions

---

## v3.0.9 - v.3.1.1 (04/05/2021)

* Fab can now show the number of new incoming messages
* The fab color will now depend on the main color if a custom theme is used and the fab settings are
  not added
* The built-in file picker has been removed for all android versions.
* Downloaded files are now saved to the public Downloads folder

#### Bug Fixes:

- Fixed looping of automatic scroll on new agent message
- Fixed the initialization bug on Android 6.0
- [#41](https://github.com/helpcrunch/android-sdk-demo/issues/41) Fatal Exception:
  com.google.android.gms.tasks.RuntimeExecutionException

---

## v3.0.8 (17/04/2021)

* Added functionality for previewing articles from the knowledge base
* Support for sending files on Android 11
* Pre chat form redesign. Pre chat form can now be changed on the fly using the Android application
  settings in our web-console
* Notifications changed. Added support for response with notification

#### Bug Fixes:

- [#33](https://github.com/helpcrunch/android-sdk-demo/issues/33) Duplicate class a.a.a.a found in
  modules
- [#31](https://github.com/helpcrunch/android-sdk-demo/issues/31) NPE: Attempt to invoke virtual
  method 'void androidx.recyclerview.widget.RecyclerView.o0(int)'
- [#26](https://github.com/helpcrunch/android-sdk-demo/issues/26) OutOfMemoryErrors in
  3.0.8-alpha.02
- [#28](https://github.com/helpcrunch/android-sdk-demo/issues/28) ConcurrentModificationException
- [#25](https://github.com/helpcrunch/android-sdk-demo/issues/25) Can only download HTTP/HTTPS URIs

---

## v3.0.7 (09/11/2020)

* More stable for the Xamarin apps
* Images and markdown support for broadcast messages
* Now a message longer than 5000 characters is split into several messages
* Bug fixes and improvements

---

## v3.0.6 (24/09/2020)

Bug fixes and improvements

* More stable for the Cordova apps
* Fixed crashes after excluding EmojiCompat
* Fixed crashes with Firebase push-notifications when app is terminated
* Optimizing memory usage

---

## v3.0.1 (31/08/2020)

* Migration to a new service
* Bug fixes and other improvements

---

## v2.0.5 (17/03/2020)

* Fixed bug with pre-chat form user data
* Small code improvements

---

## v2.0.3 (31/03/2020)

Bug fixes and other improvements
---

## v2.0.2 (18/03/2020)

* Added https://github.com/helpcrunch/android-sdk-demo/issues/11
* OkHttpProfiler removed from dependencies
* Enhanced user event tracking. Now you can send more data in the `Map<String, Object>`
* Bug fixes and other improvements

---

## v2.0.1 (27/02/2020)

* Fixed Bug with wrong chat theme when launch from notifications
* Fixed https://github.com/helpcrunch/android-sdk-demo/issues/12
* Download and Upload services replaced with `Workers`
* Migraded from `android.arch.work` to `androidx.work`
* Now HelpCrunch starts up automatically using a `ContentProvider` defined in the HelpCrunch SDK.
  There is no longer any need to pass the application to the `initialize` function

---

## v2.0.0-rc.5 (11/02/2020)

* Bug with server time fixed
* Video parsing fixed
* Fixed tabs crash with different AndroidX appcompat versions
* Added the ability to disable the display of emoji and SVG images to reduce the size of the
  application
* Added image keyboard support

---

## v2.0.0-rc.3 (24/01/2020)

* Tablet support
* Image keyboard support
* SVG images support. [More...](https://github.com/helpcrunch/android-sdk-demo#svg-support)
* Hidden agents are no longer displayed
* Video support added in complex messages
* Bug fixes and other improvements

---

## v2.0.0-beta19 (13/11/2019)

* Improved the ability to update the user using the method. The user immediately appears online and
  is added to contacts
* Bug fixes and other improvements

---
