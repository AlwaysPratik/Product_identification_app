package com.example.product_identification_app

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Build
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.LinearLayout

class ScanBackgroundLayout(context: Context, attrs: AttributeSet) : LinearLayout(context, attrs) {
    private val scanHeight = 28f * resources.displayMetrics.density
    private val scanPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, scanHeight,
            intArrayOf(0x0079E0C9, 0x2479E0C9, 0x0079E0C9),
            null, Shader.TileMode.CLAMP
        )
    }
    private var progress = 0f
    private val scan = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 4800L
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            progress = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        setWillNotDraw(false)
        clipToOutline = true
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        val motionEnabled = Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            ValueAnimator.areAnimatorsEnabled()
        if (visibility == View.VISIBLE && motionEnabled) {
            if (!scan.isStarted) scan.start()
        } else {
            scan.cancel()
            progress = 0f
            invalidate()
        }
    }

    override fun onDetachedFromWindow() {
        scan.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!scan.isStarted) return
        val y = progress * (height + scanHeight) - scanHeight
        canvas.save()
        canvas.translate(0f, y)
        canvas.drawRect(0f, 0f, width.toFloat(), scanHeight, scanPaint)
        canvas.restore()
    }
}
