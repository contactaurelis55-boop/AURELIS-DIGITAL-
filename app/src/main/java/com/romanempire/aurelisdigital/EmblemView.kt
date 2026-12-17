package com.romanempire.aurelisdigital

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.animation.doOnEnd
import kotlin.math.cos
import kotlin.math.sin

class EmblemView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    private val gold = 0xFFD8B66A.toInt()
    private val paleGold = 0xFFF5DEA0.toInt()
    private val navy = 0xFF14243A.toInt()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var reveal = 0f
    private var rotation = 0f
    private var animator: ValueAnimator? = null

    fun reveal() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1100L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                reveal = it.animatedValue as Float
                rotation = (1f - reveal) * 18f
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) * 0.39f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.rotate(rotation)
        paint.shader = RadialGradient(
            0f, -radius * 0.15f, radius * 1.35f,
            intArrayOf(0x66D8B66A, 0x00D8B66A),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(0f, 0f, radius * 1.35f, paint)
        paint.shader = null
        paint.style = Paint.Style.FILL
        paint.color = navy
        canvas.drawCircle(0f, 0f, radius, paint)
        paint.shader = android.graphics.LinearGradient(
            -radius, -radius, radius, radius,
            intArrayOf(paleGold, gold, 0xFF805B24.toInt(), paleGold),
            null,
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = radius * 0.075f
        canvas.drawCircle(0f, 0f, radius * 0.91f, paint)
        paint.shader = null
        paint.color = gold
        paint.strokeWidth = radius * 0.035f
        paint.strokeCap = Paint.Cap.ROUND
        paint.style = Paint.Style.STROKE
        canvas.drawCircle(0f, 0f, radius * 1.1f, paint)
        for (index in 0 until 12) {
            val angle = Math.toRadians(index * 30.0)
            val inner = radius * 1.01f
            val outer = radius * if (index % 3 == 0) 1.2f else 1.12f
            canvas.drawLine(
                (cos(angle) * inner).toFloat(),
                (sin(angle) * inner).toFloat(),
                (cos(angle) * outer).toFloat(),
                (sin(angle) * outer).toFloat(),
                paint
            )
        }
        paint.style = Paint.Style.FILL
        paint.color = paleGold
        paint.typeface = Typeface.create("serif", Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = radius * 1.05f
        paint.alpha = (255 * reveal).toInt()
        canvas.drawText("A", 0f, radius * 0.37f, paint)
        paint.alpha = 255
        canvas.restore()
    }
}
