package com.helpcrunch.demo.screens

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.ColorInt
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.widget.addTextChangedListener
import com.helpcrunch.demo.R
import com.helpcrunch.demo.databinding.ActivityMainNewBinding
import com.helpcrunch.library.core.Callback
import com.helpcrunch.library.core.HCError
import com.helpcrunch.library.core.HelpCrunch
import com.helpcrunch.library.core.models.chat.HCChatMessage
import com.helpcrunch.library.core.options.HCOptions
import com.helpcrunch.library.core.options.chat.HCChatViewType
import java.util.Locale
import kotlin.random.Random.Default.nextInt

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainNewBinding

    // Keep the references: only the same object is removed in onDestroy
    private val stateListener = HelpCrunch.StateListener { state -> onChatStateChanged(state) }
    private val eventListener = HelpCrunch.EventListener { event, data -> onHelpCrunchEvent(event, data) }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityMainNewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()

        HelpCrunch.addEventListener(eventListener)
        HelpCrunch.addStateListener(stateListener)

        // Android 13 and newer show no notifications until the user allows them.
        // In your app, ask when the user can see why, for example after their first message
        if (savedInstanceState == null) {
            HelpCrunch.registerForRemoteNotifications()
        }
    }

    override fun onResume() {
        super.onResume()
        updateUnreadMessages()
        handleCurrentCustomer()
    }

    override fun onDestroy() {
        super.onDestroy()
        HelpCrunch.removeEventListener(eventListener)
        HelpCrunch.removeStateListener(stateListener)
    }

    private fun initViews() = with(binding) {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                insets.left,
                insets.top,
                insets.right,
                0
            )

            binding.bottomSpacing.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = insets.bottom
            }

            WindowInsetsCompat.CONSUMED
        }

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true

        openKbArticle.isEnabled = false
        chatButton.setOnClickListener { handleOpenChatClicked() }
        openKbArticle.setOnClickListener { handleKnowledgeBaseClicked() }
        sendMessageButton.setOnClickListener { openSendMessageScreen() }
        userBlock.setOnClickListener {
            openUserDataScreen()
        }
        logoutButton.setOnClickListener { logout() }
        val versionText = "SDK: v${HelpCrunch.getVersion()}"
        version.text = versionText
        state.text = getStateString(HelpCrunch.getState())
        articleIdEditText.addTextChangedListener(afterTextChanged = {
            openKbArticle.isEnabled = articleIdEditText.text.isNullOrBlank().not()
        })
    }

    private fun handleCurrentCustomer() = with(binding) {
        val user = HelpCrunch.getUser()

        val name = user?.name ?: user?.userId

        userAvatar.text = name.getPlaceholderText()
        userName.text = name ?: "No user passed to the SDK"
    }

    private fun getStateString(state: HelpCrunch.State): CharSequence {
        return when (state) {
            HelpCrunch.State.IDLE -> getStateSpannableString("Idle", Color.GRAY)
            HelpCrunch.State.READY -> getStateSpannableString("Ready", Color.parseColor("#4c82f8"))
            HelpCrunch.State.LOADING -> getStateSpannableString("Loading...", Color.LTGRAY)
            HelpCrunch.State.CONTACT_BLOCKED -> getStateSpannableString("User is blocked", Color.RED)
            HelpCrunch.State.ERROR -> getStateSpannableString(
                "Error: ${HelpCrunch.getLastError()?.code ?: "unknown"}",
                Color.RED
            )
        }
    }

    private fun logout() = with(binding) {
        logoutButtonIcon.setLoading(true)
        logoutButton.isEnabled = false

        HelpCrunch.logout(object : Callback<Any?>() {
            override fun onSuccess(result: Any?) {
                Toast.makeText(this@MainActivity, "Success", Toast.LENGTH_SHORT).show()
                clearBadge()
                handleCurrentCustomer()
                logoutButtonIcon.setLoading(false)
                logoutButton.isEnabled = true
            }

            override fun onError(error: HCError) {
                showError(error)
                handleCurrentCustomer()
                logoutButtonIcon.setLoading(false)
                logoutButton.isEnabled = true
            }
        })
    }

    private fun clearBadge() = with(binding) {
        badgeTv.text = null
        badgeView.visibility = View.INVISIBLE
    }

    private fun openChat() {
        setChatScreenButtonParameters(View.GONE, View.VISIBLE, false)

        HelpCrunch.openChat(createOptions(), object : Callback<Any?>() {
            override fun onSuccess(result: Any?) {
                setChatScreenButtonParameters(View.VISIBLE, View.GONE, true)
            }

            override fun onError(error: HCError) {
                showError(error)
                setChatScreenButtonParameters(View.VISIBLE, View.GONE, true)
            }
        })
    }

    private fun openKnowledgeBase() {
        binding.openKbArticle.isEnabled = false

        HelpCrunch.openKBArticle(
            articleId = binding.articleIdEditText.text.toString().trim(),
            // Without a language the article opens in the knowledge base's one
            lang = binding.articleLangEditText.text.toString().trim().ifEmpty { null },
            options = createOptions(),
            callback = object : Callback<Any?>() {
                override fun onSuccess(result: Any?) {
                    binding.openKbArticle.isEnabled = true
                }

                override fun onError(error: HCError) {
                    showError(error)
                    binding.openKbArticle.isEnabled = true
                }
            }
        )
    }

    private fun createOptions(): HCOptions {
        val optionsBuilder = HCOptions.Builder()

        if (binding.colorGroup.checkedChipId == R.id.random_color) {
            optionsBuilder.setWidgetColor(randomColor())
        }

        createChatViewType()?.let { optionsBuilder.setChatViewType(it) }

        return optionsBuilder.build()
    }

    private fun showError(error: HCError) {
        val message = when (error.code) {
            HCError.CONTACT_BLOCKED -> "The user is blocked and can't use the chat"
            HCError.WIDGET_DISABLED -> "The chat is turned off in the HelpCrunch settings"
            HCError.CHANNEL_NOT_FOUND -> "The Android channel is not found. Check the values in App.kt"
            else -> error.toString()
        }

        Log.w(TAG, error.toString())
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun handleOpenChatClicked() {
        openChat()
        clearBadge()
        HelpCrunch.trackEvent(
            "Event chat opened",
            mapOf("screen" to "main")
        )
    }

    private fun handleKnowledgeBaseClicked() {
        openKnowledgeBase()
        clearBadge()
        HelpCrunch.trackEvent(
            "Event KB opened",
            mapOf("screen" to "main")
        )
    }

    private fun updateUnreadMessages() {
        HelpCrunch.getUnreadChatsNumber(object : Callback<Int>() {
            override fun onSuccess(result: Int) {
                setVisibilityForUnreadMessagesBadge(result)
            }

            override fun onError(error: HCError) {
                Log.w(TAG, error.toString())
            }
        })
    }

    private fun setVisibilityForUnreadMessagesBadge(count: Int) = with(binding) {
        badgeView.isVisible = count > 0
        badgeTv.text = count.toString()
    }

    private fun setChatScreenButtonParameters(
        logoVisible: Int,
        progressVisible: Int,
        buttonEnabled: Boolean
    ) = with(binding) {
        progressOpen.visibility = progressVisible
        logoBtn.visibility = logoVisible
        chatButton.isEnabled = buttonEnabled
    }

    private fun openCustomUserDataScreen() {
        startActivity(Intent(this@MainActivity, CustomUserDataActivity::class.java))
    }

    private fun openUserDataScreen() {
        startActivity(Intent(this@MainActivity, UserDataActivity::class.java))
    }

    private fun openSendMessageScreen() {
        startActivity(Intent(this@MainActivity, SendMessageActivity::class.java))
    }

    private fun getStateSpannableString(state: String, @ColorInt color: Int): CharSequence {
        return buildSpannedString {
            inSpans(ForegroundColorSpan(color)) {
                append(state)
            }
        }
    }

    private fun onHelpCrunchEvent(event: HelpCrunch.Event, data: Map<String, Any?>) {
        when (event) {
            HelpCrunch.Event.ON_CHAT_OPEN -> Log.i(TAG, "Chat opened")
            HelpCrunch.Event.ON_CHAT_CLOSE -> Log.i(TAG, "Chat closed")

            HelpCrunch.Event.ON_NEW_UNREAD_CHAT -> {
                val unreadChats = data[HelpCrunch.UNREAD_CHATS] as? Int ?: 0
                Log.i(TAG, "Unread chats: $unreadChats")
                setVisibilityForUnreadMessagesBadge(unreadChats)
            }

            HelpCrunch.Event.ON_CUSTOMER_MESSAGE,
            HelpCrunch.Event.ON_AGENT_MESSAGE -> {
                val message = data[HelpCrunch.MESSAGE] as? HCChatMessage
                Log.i(TAG, "$event. Chat id: ${message?.chat}")
            }

            HelpCrunch.Event.ON_PRE_CHAT_FORM_SUBMIT -> Log.i(TAG, "Pre-chat form submitted")

            HelpCrunch.Event.ON_CONTACT_BLOCKED -> {
                Log.i(TAG, "User is blocked: ${data[HelpCrunch.BLOCKED]}")
            }

            HelpCrunch.Event.ON_FILE_URL,
            HelpCrunch.Event.ON_ANY_OTHER_URL -> {
                Log.i(TAG, "Url opened: ${data[HelpCrunch.URL]}")
            }

            HelpCrunch.Event.ON_FIREBASE_NOTIFICATION -> {
                Log.i(TAG, "A Firebase message that is not HelpCrunch's")
            }
        }
    }

    private fun onChatStateChanged(state: HelpCrunch.State) {
        binding.state.text = getStateString(state)
    }

    private fun createChatViewType(): HCChatViewType? {
        return when (binding.chatStateGroup.checkedChipId) {
            R.id.chat_only -> HCChatViewType.CHAT_ONLY
            R.id.chat_first -> HCChatViewType.CHAT_FIRST
            R.id.kb_only -> HCChatViewType.KB_ONLY
            R.id.kb_first -> HCChatViewType.KB_FIRST
            else -> null
        }

    }

    private fun randomColor(): Int {
        return Color.argb(255, nextInt(256), nextInt(256), nextInt(256))
    }

    /**
     * Converts full name to a two letters placeholder
     *
     * eg. Alex Gooday -> AG
     *
     * @return two letters placeholder and "?" if placeholder can't be generated
     */
    private fun String?.getPlaceholderText(upperCase: Boolean = true): String {
        if (this.isNullOrBlank()) return "?"

        val nickNameParts = split(" ").dropLastWhile { it.isEmpty() }.toTypedArray()
        val nickNamePart = nickNameParts[0]

        var letter1 = ""
        var letter2 = ""

        if (nickNamePart.isNotEmpty()) {
            letter1 = nickNamePart[0].toString()
        }

        if (nickNameParts.size > 1) {
            val nickNamePart1 = nickNameParts[1]
            if (nickNamePart1.isNotEmpty()) {
                letter2 = nickNamePart1[0].toString()
            }
        } else if (nickNamePart.length > 1) {
            letter2 = nickNamePart[1].toString()
        }

        var placeholderText = letter1 + letter2

        if (placeholderText.isEmpty()) {
            placeholderText = "?"
        }

        return if (upperCase) placeholderText.uppercase(Locale.getDefault()) else placeholderText
    }

    private companion object {
        const val TAG = "HelpCrunchDemo"
    }
}
