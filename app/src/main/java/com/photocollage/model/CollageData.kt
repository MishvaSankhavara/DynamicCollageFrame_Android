package com.photocollage.model

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.RectF
import android.net.Uri

/** Mutable normalized frame (0..1 of canvas). */
data class FrameLayout(
    var left:   Float,
    var top:    Float,
    var right:  Float,
    var bottom: Float
)

data class CollageLayoutTemplate(
    val id:         Int,
    val name:       String,
    val frames:     List<FrameLayout>,
    val imageCount: Int
)

/**
 * Live collage cell.
 * frameRect is a mutable RectF (pixel coords). We update it in-place during resize.
 */
data class CollageCell(
    val uri:         Uri,
    var bitmap:      Bitmap,
    val frameRect:   RectF,
    val imageMatrix: Matrix  = Matrix(),
    var isSelected:  Boolean = false
) {
    /** Min scale = cover entire frame with no empty edges. */
    val minScale: Float
        get() = maxOf(
            frameRect.width()  / bitmap.width.toFloat(),
            frameRect.height() / bitmap.height.toFloat()
        )
}

/**
 * One draggable edge handle on a selected frame.
 *
 * side: 0=TOP, 1=RIGHT, 2=BOTTOM, 3=LEFT
 *
 * selectedIdx       — the cell being resized
 * neighbourIndices  — cells on the other side of this edge (shrink/grow opposite)
 * isMovable         — false for canvas-boundary edges (can't resize)
 * normalizedPos     — current position of this edge in 0..1 space
 * minNorm/maxNorm   — clamping limits
 */
data class FrameEdgeHandle(
    val side:             Int,          // 0=TOP 1=RIGHT 2=BOTTOM 3=LEFT
    val selectedIdx:      Int,
    val neighbourIndices: List<Int>,    // frames on the OTHER side of this edge
    val sameEdgeIndices:  List<Int>,    // frames in the same row/column sharing this edge
    val isMovable:        Boolean,
    var normalizedPos:    Float,
    val minNorm:          Float,
    val maxNorm:          Float
) {
    val isVertical get() = side == 1 || side == 3  // RIGHT or LEFT → vertical bar
}
