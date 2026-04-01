package com.photocollage.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.photocollage.model.CollageLayoutTemplate
import com.photocollage.util.BitmapUtils

class LayoutPreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val gap = 3f * resources.displayMetrics.density
    private val cornerRadius = 4f * resources.displayMetrics.density

    private val palette = listOf(
        0xFF6C63FF.toInt(), 0xFF48C9B0.toInt(), 0xFFE67E22.toInt(),
        0xFF3498DB.toInt(), 0xFFE74C3C.toInt(), 0xFF2ECC71.toInt(),
        0xFF9B59B6.toInt(), 0xFFF39C12.toInt(), 0xFF1ABC9C.toInt()
    )

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val bgPaint = Paint().apply {
        style = Paint.Style.FILL
        color = 0xFF1E1E2E.toInt()
    }

    var template: CollageLayoutTemplate? = null
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        val tmpl = template ?: return
        tmpl.frames.forEachIndexed { index, frame ->
            val rect = BitmapUtils.frameToPixel(frame, width, height, gap)
            fillPaint.color = palette[index % palette.size]
            val path = Path().apply {
                addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW)
            }
            canvas.drawPath(path, fillPaint)
        }
    }
}
