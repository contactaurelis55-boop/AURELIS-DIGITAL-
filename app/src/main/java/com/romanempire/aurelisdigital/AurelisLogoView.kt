package com.romanempire.aurelisdigital

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View

class AurelisLogoView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gold = 0xFFE7B94F.toInt()
    private val paleGold = 0xFFFFE58B.toInt()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val side = minOf(width, height).toFloat()
        if (side <= 0f) return
        canvas.save()
        canvas.translate((width - side) / 2f, (height - side) / 2f)
        canvas.scale(side / DESIGN_SIZE, side / DESIGN_SIZE)
        drawFrame(canvas)
        drawGrowthMark(canvas)
        drawMonogram(canvas)
        drawWordmark(canvas)
        drawCrownAndLaurel(canvas)
        canvas.restore()
    }

    private fun drawFrame(canvas: Canvas) {
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            100f, 60f, 920f, 960f,
            intArrayOf(0xFF090A0C.toInt(), 0xFF171411.toInt(), 0xFF08090B.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(18f, 18f, 1006f, 1006f), 205f, 205f, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 17f
        paint.shader = LinearGradient(
            80f, 28f, 930f, 990f,
            intArrayOf(0xFFFFED9B.toInt(), 0xFFD58D16.toInt(), 0xFFFFD65B.toInt(), 0xFF9D5E0A.toInt(), 0xFFFFE989.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(RectF(34f, 34f, 990f, 990f), 188f, 188f, paint)
        paint.strokeWidth = 4f
        paint.color = 0xFFFFECA3.toInt()
        paint.shader = null
        canvas.drawRoundRect(RectF(53f, 53f, 971f, 971f), 168f, 168f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 29f
        paint.strokeCap = Paint.Cap.ROUND
        paint.shader = LinearGradient(
            90f, 100f, 570f, 450f,
            intArrayOf(0xFFFFE779.toInt(), 0xFFD48610.toInt(), 0x00000000),
            null,
            Shader.TileMode.CLAMP
        )
        val topSweep = Path().apply {
            moveTo(76f, 336f)
            cubicTo(103f, 151f, 269f, 78f, 495f, 72f)
            cubicTo(339f, 119f, 160f, 218f, 77f, 422f)
        }
        canvas.drawPath(topSweep, paint)
        val bottomSweep = Path().apply {
            moveTo(443f, 950f)
            cubicTo(729f, 944f, 925f, 859f, 958f, 634f)
            cubicTo(921f, 819f, 761f, 899f, 443f, 950f)
        }
        paint.shader = LinearGradient(
            430f, 940f, 960f, 660f,
            intArrayOf(0x00000000, 0xFFFFD853.toInt(), 0xFFE39412.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(bottomSweep, paint)
        paint.shader = null
    }

    private fun drawGrowthMark(canvas: Canvas) {
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f, 245f, 0f, 355f,
            intArrayOf(0xFFFFF19B.toInt(), 0xFFDB9718.toInt(), 0xFF9D600C.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        val widths = floatArrayOf(56f, 62f, 65f, 70f)
        val heights = floatArrayOf(34f, 55f, 76f, 102f)
        var x = 533f
        for (index in widths.indices) {
            canvas.drawRect(x, 355f - heights[index], x + widths[index], 355f, paint)
            x += widths[index] + 20f
        }
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 12f
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeJoin = Paint.Join.ROUND
        paint.shader = LinearGradient(
            520f, 335f, 720f, 155f,
            intArrayOf(0xFFFFD95A.toInt(), 0xFFFFEE9B.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        val arrow = Path().apply {
            moveTo(520f, 320f)
            cubicTo(603f, 298f, 690f, 242f, 759f, 163f)
        }
        canvas.drawPath(arrow, paint)
        paint.style = Paint.Style.FILL
        val arrowHead = Path().apply {
            moveTo(737f, 169f)
            lineTo(780f, 145f)
            lineTo(773f, 192f)
            close()
        }
        canvas.drawPath(arrowHead, paint)
        paint.shader = null
    }

    private fun drawMonogram(canvas: Canvas) {
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("serif", Typeface.BOLD)
        paint.textSize = 370f
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f, 345f, 0f, 595f,
            intArrayOf(0xFFFFF3A3.toInt(), 0xFFE3A421.toInt(), 0xFFAA6C0D.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawText("A", 421f, 582f, paint)
        paint.shader = LinearGradient(
            0f, 360f, 0f, 595f,
            intArrayOf(0xFFFFFDF4.toInt(), 0xFFB6B7B8.toInt(), 0xFF626467.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawText("D", 626f, 580f, paint)
        paint.shader = null

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 17f
        paint.strokeCap = Paint.Cap.ROUND
        paint.shader = LinearGradient(
            185f, 590f, 851f, 431f,
            intArrayOf(0x00FFC535, 0xFFFFD447.toInt(), 0xFFFFF0A1.toInt(), 0xFFD28A12.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        val orbit = Path().apply {
            moveTo(232f, 559f)
            cubicTo(386f, 411f, 592f, 624f, 787f, 448f)
        }
        canvas.drawPath(orbit, paint)
        paint.shader = null
    }

    private fun drawWordmark(canvas: Canvas) {
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("serif", Typeface.NORMAL)
        paint.textSize = 101f
        paint.shader = LinearGradient(
            0f, 640f, 0f, 732f,
            intArrayOf(0xFFFFFFFF.toInt(), 0xFFD7D5D0.toInt(), 0xFF8A8781.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawText("AURÉLIS", 512f, 723f, paint)

        paint.shader = null
        paint.color = gold
        paint.textSize = 49f
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        canvas.drawText("D I G I T A L", 512f, 786f, paint)
        paint.strokeWidth = 3f
        paint.style = Paint.Style.STROKE
        canvas.drawLine(177f, 765f, 270f, 765f, paint)
        canvas.drawLine(754f, 765f, 847f, 765f, paint)
        paint.style = Paint.Style.FILL
    }

    private fun drawCrownAndLaurel(canvas: Canvas) {
        paint.shader = LinearGradient(
            0f, 824f, 0f, 930f,
            intArrayOf(0xFFFFEC86.toInt(), 0xFFE4A51F.toInt(), 0xFF9B630E.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 7f
        paint.strokeCap = Paint.Cap.ROUND
        val leftBranch = Path().apply {
            moveTo(512f, 936f)
            cubicTo(427f, 899f, 376f, 858f, 352f, 817f)
        }
        val rightBranch = Path().apply {
            moveTo(512f, 936f)
            cubicTo(597f, 899f, 648f, 858f, 672f, 817f)
        }
        canvas.drawPath(leftBranch, paint)
        canvas.drawPath(rightBranch, paint)

        for (index in 0 until 7) {
            val progress = (index + 1) / 8f
            val lx = 352f + progress * 132f
            val ly = 817f + progress * 84f
            val rx = 672f - progress * 132f
            val ry = ly
            drawLeaf(canvas, lx, ly, -35f + index * 3f)
            drawLeaf(canvas, rx, ry, 35f - index * 3f)
        }

        paint.style = Paint.Style.FILL
        val crown = Path().apply {
            moveTo(455f, 874f)
            lineTo(443f, 830f)
            lineTo(474f, 851f)
            lineTo(512f, 810f)
            lineTo(550f, 851f)
            lineTo(581f, 830f)
            lineTo(569f, 874f)
            close()
        }
        canvas.drawPath(crown, paint)
        paint.shader = null
        paint.color = 0xFF08090B.toInt()
        canvas.drawRect(465f, 868f, 559f, 878f, paint)
        paint.color = paleGold
        canvas.drawCircle(443f, 830f, 7f, paint)
        canvas.drawCircle(512f, 810f, 8f, paint)
        canvas.drawCircle(581f, 830f, 7f, paint)
    }

    private fun drawLeaf(canvas: Canvas, x: Float, y: Float, angle: Float) {
        canvas.save()
        canvas.rotate(angle, x, y)
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            x - 12f, y - 10f, x + 12f, y + 10f,
            intArrayOf(0xFFFFE789.toInt(), 0xFFD58F13.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawOval(RectF(x - 9f, y - 19f, x + 9f, y + 19f), paint)
        paint.shader = null
        canvas.restore()
    }

    companion object {
        private const val DESIGN_SIZE = 1024f
    }
}
