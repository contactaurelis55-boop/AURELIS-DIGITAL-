package com.romanempire.aurelisdigital

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.animation.doOnEnd
import kotlin.math.cos
import kotlin.math.sin

class SplashView(context: Context, private val onFinished: () -> Unit) : View(context) {
    private data class Particle(
        val angle: Float,
        val radius: Float,
        val size: Float,
        val speed: Float,
        val alpha: Int
    )

    private val gold = 0xFFD8B66A.toInt()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val particles = List(48) { index ->
        Particle(
            angle = index * 137.5f,
            radius = 0.27f + ((index * 17) % 70) / 100f,
            size = 1f + index % 3,
            speed = 0.5f + (index % 5) * 0.11f,
            alpha = 55 + (index * 31) % 160
        )
    }
    private var phase = 0f
    private var animator: ValueAnimator? = null
    private var finished = false
    private val emblem = EmblemView(context)

    init {
        setBackgroundColor(0xFF080A0F.toInt())
        emblem.reveal()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1700L
            interpolator = LinearInterpolator()
            addUpdateListener {
                phase = it.animatedFraction
                invalidate()
            }
            doOnEnd {
                if (!finished) {
                    finished = true
                    onFinished()
                }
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
        val centerX = width / 2f
        val centerY = height * 0.39f
        val scale = minOf(width, height).toFloat()
        particles.forEach { particle ->
            val angle = Math.toRadians((particle.angle + phase * 90f * particle.speed).toDouble())
            paint.color = gold
            paint.alpha = particle.alpha
            canvas.drawCircle(
                centerX + cos(angle).toFloat() * scale * particle.radius * 0.49f,
                centerY + sin(angle).toFloat() * scale * particle.radius * 0.49f,
                particle.size,
                paint
            )
        }
        paint.alpha = 255
        val emblemSize = scale * 0.42f
        emblem.measure(
            MeasureSpec.makeMeasureSpec(emblemSize.toInt(), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(emblemSize.toInt(), MeasureSpec.EXACTLY)
        )
        canvas.save()
        canvas.translate(centerX - emblemSize / 2f, centerY - emblemSize / 2f)
        emblem.layout(0, 0, emblemSize.toInt(), emblemSize.toInt())
        emblem.draw(canvas)
        canvas.restore()

        paint.color = 0xFFF5DEA0.toInt()
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("serif", Typeface.BOLD)
        paint.textSize = scale * 0.065f
        canvas.drawText("AURÉLIS DIGITAL", centerX, height * 0.72f, paint)
        paint.color = 0xFFA7A39A.toInt()
        paint.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        paint.textSize = scale * 0.033f
        canvas.drawText("THE FUTURE OF DIGITAL EXPERIENCES", centerX, height * 0.77f, paint)
        paint.color = 0xFF48381C.toInt()
        paint.strokeWidth = scale * 0.004f
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(
            centerX - scale * 0.13f, height * 0.85f,
            centerX + scale * 0.13f, height * 0.85f, paint
        )
        paint.color = 0xFFE2C780.toInt()
        canvas.drawLine(
            centerX - scale * 0.13f, height * 0.85f,
            centerX - scale * 0.13f + scale * 0.26f * phase, height * 0.85f, paint
        )
    }
}
