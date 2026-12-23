package com.helpcrunch.demo.views

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.content.withStyledAttributes
import androidx.core.view.isVisible
import com.helpcrunch.demo.R

/**
 * An icon that turns into a progress indicator while something is loading
 */
class IconProgressView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : FrameLayout(context, attrs) {
    private val icon = AppCompatImageView(context)
    private val progress = ProgressBar(context)

    init {
        context.withStyledAttributes(attrs, R.styleable.IconProgressView) {
            icon.setImageResource(getResourceId(R.styleable.IconProgressView_srcCompat, 0))
        }
        progress.indeterminateTintList = ColorStateList.valueOf(Color.WHITE)

        addView(icon, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        addView(progress, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        setLoading(false)
    }

    fun setLoading(isLoading: Boolean) {
        icon.isVisible = isLoading.not()
        progress.isVisible = isLoading
    }
}
