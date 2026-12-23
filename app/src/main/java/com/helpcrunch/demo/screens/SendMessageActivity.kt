package com.helpcrunch.demo.screens

import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.os.Bundle
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.text.buildSpannedString
import androidx.core.text.inSpans
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.helpcrunch.demo.R
import com.helpcrunch.demo.databinding.ActivitySendMessageBinding
import com.helpcrunch.library.core.Callback
import com.helpcrunch.library.core.HCError
import com.helpcrunch.library.core.HelpCrunch

class SendMessageActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySendMessageBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySendMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun initViews() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                insets.left,
                insets.top,
                insets.right,
                insets.bottom
            )

            WindowInsetsCompat.CONSUMED
        }

        WindowCompat.getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = true

        setSupportActionBar(binding.toolbar)

        if (supportActionBar != null) {
            supportActionBar!!.setTitle(R.string.send_message)
            supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        }

        binding.sendText.setOnClickListener { v: View? -> sendMessage() }
    }

    private fun sendMessage() {
        val text = binding.messageText.text.toString()

        if (text.isBlank()) {
            Toast.makeText(this, R.string.message_is_empty, Toast.LENGTH_SHORT).show()
            return
        }

        showProgress(true)

        // Each call starts a new conversation. The callback answers once the message is sent or refused
        HelpCrunch.sendUserMessage(text, object : Callback<String?>() {
            override fun onSuccess(result: String?) {
                showProgress(false)
                addMessage(result)
            }

            override fun onError(error: HCError) {
                showProgress(false)
                addMessage(buildSpannedString {
                    inSpans(
                        ForegroundColorSpan(
                            ContextCompat.getColor(this@SendMessageActivity, R.color.colorError)
                        )
                    ) {
                        append(error.toString())
                    }
                })
            }
        })
    }

    private fun showProgress(isProgress: Boolean) = with(binding) {
        sendTextIcon.setLoading(isProgress)
        sendText.isEnabled = isProgress.not()
    }

    private fun addMessage(resultData: CharSequence?) {
        val drawable = ResourcesCompat.getDrawable(resources, R.drawable.ic_send, null)
        drawable!!.colorFilter = PorterDuffColorFilter(
            ContextCompat.getColor(this, R.color.colorBlue),
            PorterDuff.Mode.SRC_IN
        )
        drawable.setBounds(0, 0, drawable.intrinsicWidth, drawable.intrinsicHeight)
        val textView = AppCompatTextView(this)
        textView.gravity = Gravity.CENTER_VERTICAL
        textView.setCompoundDrawables(drawable, null, null, null)
        textView.text = resultData
        textView.compoundDrawablePadding = resources.getDimensionPixelSize(R.dimen.messages_padding)
        binding.messages.addView(textView)
    }
}
