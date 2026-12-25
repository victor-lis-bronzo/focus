package dev.focus.app.service

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.compose.ui.graphics.toArgb
import dev.focus.app.R
import dev.focus.app.ui.Brasa
import dev.focus.app.ui.Texts
import dev.focus.core.Visit

/** How long the user has been in the app, always in sight above it. It takes no touches. Main thread only. */
class VisitTimer(private val context: Context) {
    private val windows = context.getSystemService(WindowManager::class.java)
    private var shown: TextView? = null

    fun show(visit: Visit) {
        val view = shown ?: create().also { shown = it }
        val time = Texts.timer(visit.seconds)
        val text = SpannableString("$time  ${Texts.today(visit.todaySeconds)}")
        text.setSpan(RelativeSizeSpan(0.7f), time.length, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text.setSpan(ForegroundColorSpan(Brasa.muted.toArgb()), time.length, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        view.text = text
    }

    fun hide() {
        shown?.let(windows::removeViewImmediate)
        shown = null
    }

    private fun create(): TextView {
        fun dp(value: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), context.resources.displayMetrics).toInt()
        val view = TextView(context).apply {
            typeface = resources.getFont(R.font.archivo)
            fontVariationSettings = "'wght' 800"
            // Digits of equal width, so that the strip does not shake every second.
            fontFeatureSettings = "'tnum'"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            setTextColor(Brasa.ink.toArgb())
            maxLines = 1
            setPadding(dp(12), dp(4), dp(12), dp(4))
            background = GradientDrawable().apply {
                setColor(Brasa.ground.copy(alpha = 0.85f).toArgb())
                setStroke(dp(1), Brasa.accent.toArgb())
                cornerRadius = dp(8).toFloat()
            }
            // A screen reader would speak every second.
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val layout = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            // Below the top bar of the apps, where the search field and the buttons are.
            y = dp(TOP_DP)
        }
        windows.addView(view, layout)
        return view
    }

    companion object {
        const val TOP_DP = 56
    }
}
