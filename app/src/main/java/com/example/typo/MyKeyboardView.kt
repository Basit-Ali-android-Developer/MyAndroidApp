package com.example.typo

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.inputmethodservice.Keyboard
import android.inputmethodservice.KeyboardView
import android.util.AttributeSet
import androidx.core.content.ContextCompat

class MyKeyboardView(context: Context, attrs: AttributeSet) : KeyboardView(context, attrs) {

    var keyTypeface: Typeface = Typeface.DEFAULT
    var keyTextColor: Int = 0xFF000000.toInt()
    var keyColor: Int = 0xFFFFFFFF.toInt()
    var keyBackgroundDrawable: Drawable? = ContextCompat.getDrawable(context, R.drawable.key_bg)
    var keyboardBackgroundDrawable: Drawable? = ContextCompat.getDrawable(context, R.drawable.keyboard_bg_rounded)

    var backgroundTint: Int = Color.TRANSPARENT


    // Here you can set padding in pixels (convert dp if needed)
    private val internalPaddingLeft = 12
    private val internalPaddingTop = 12
    private val internalPaddingRight = 10
    private val internalPaddingBottom = 10

    private val textPaint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        textSize = 38f
    }

    override fun onDraw(canvas: Canvas) {
        val keyboard = keyboard ?: return

        // If a drawable background is set
        if (keyboardBackgroundDrawable != null) {
            keyboardBackgroundDrawable?.setBounds(0, 0, width, height)
            keyboardBackgroundDrawable?.draw(canvas)
        }
        // Otherwise draw solid color
        else {
            canvas.drawColor(backgroundTint)
        }

        // Draw keys
        for (key in keyboard.keys) {
            canvas.save()
            canvas.translate(internalPaddingLeft.toFloat(), internalPaddingTop.toFloat())
            drawKeyBackground(key, canvas)
            drawKeyLabel(key, canvas)
            drawKeyIcon(key, canvas)
            canvas.restore()
        }
    }



    private fun drawKeyBackground(key: Keyboard.Key, canvas: Canvas) {
        keyBackgroundDrawable?.let { drawable ->
            drawable.state = key.currentDrawableState
            drawable.setBounds(key.x, key.y, key.x + key.width, key.y + key.height)
            drawable.setTint(keyColor)
            drawable.draw(canvas)
        }
    }

    private fun drawKeyLabel(key: Keyboard.Key, canvas: Canvas) {
        key.label?.let { label ->
            if (key.icon == null) {
                textPaint.typeface = keyTypeface
                textPaint.color = keyTextColor
                val x = (key.x + key.width / 2).toFloat()
                val y = (key.y + key.height / 2 + textPaint.textSize / 3)
                canvas.drawText(label.toString(), x, y, textPaint)
            }
        }
    }

    private fun drawKeyIcon(key: Keyboard.Key, canvas: Canvas) {
        key.icon?.let { icon ->
            val x = key.x + (key.width - icon.intrinsicWidth) / 2
            val y = key.y + (key.height - icon.intrinsicHeight) / 2
            icon.setBounds(x, y, x + icon.intrinsicWidth, y + icon.intrinsicHeight)
            icon.draw(canvas)
        }
    }
}
