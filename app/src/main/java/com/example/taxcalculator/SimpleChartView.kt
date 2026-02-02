package com.example.taxcalculator

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

class SimpleChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val data = mutableListOf<Double>()

    private val paintLine = Paint().apply {
        color = context.getColor(R.color.primary) // ✅ POPRAWIONE
        strokeWidth = 6f
        isAntiAlias = true
        style = Paint.Style.STROKE
    }

    fun setData(values: List<Double>) {
        data.clear()
        data.addAll(values)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (data.size < 2) return

        val maxVal = max(1.0, data.maxOrNull() ?: 1.0)
        val stepX = width.toFloat() / (data.size - 1)

        var lastX = 0f
        var lastY = height - (data[0] / maxVal * height).toFloat()

        for (i in 1 until data.size) {
            val x = i * stepX
            val y = height - (data[i] / maxVal * height).toFloat()
            canvas.drawLine(lastX, lastY, x, y, paintLine)
            lastX = x
            lastY = y
        }
    }
}
