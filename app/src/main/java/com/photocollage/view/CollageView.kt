package com.photocollage.view

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.photocollage.model.CollageCell
import com.photocollage.model.CollageLayoutTemplate
import com.photocollage.model.FrameEdgeHandle
import com.photocollage.model.FrameLayout
import com.photocollage.util.BitmapUtils
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * ══════════════════════════════════════════════════════════════════
 *  CollageView — unified interactive collage canvas
 * ══════════════════════════════════════════════════════════════════
 *
 *  • Tap cell             → select; shows amber border + edge handles
 *  • Single-finger drag   → pan image inside frame
 *  • Pinch                → zoom image inside frame (pivot = pinch centre)
 *  • Double-tap           → reset image to center-crop
 *  • Drag edge handle     → resize frame + entire row / column
 *  • Long press on cell   → enter swap mode (teal highlight)
 *    – Tap another frame  → swap images between the two frames
 *    – Tap same / gap     → cancel swap
 * ══════════════════════════════════════════════════════════════════
 */
class CollageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // ─────────────────────────────── Constants ────────────────────────────────

    companion object {
        private const val GAP_DP         = 8f
        private const val CORNER_DP      = 10f
        private const val MAX_SCALE_MULT = 5f

        private const val EDGE_HANDLE_DP = 10f
        private const val EDGE_HIT_DP   = 20f
        private const val ARROW_DP      = 3f
        private const val MIN_FRAME_NORM = 0.10f
    }

    // ─────────────────────────────── dp → px ─────────────────────────────────

    private val dp          = resources.displayMetrics.density
    val gap                 = GAP_DP       * dp
    private val cornerR     = CORNER_DP    * dp
    private val edgeHandleR = EDGE_HANDLE_DP * dp
    private val edgeHitPx   = EDGE_HIT_DP   * dp
    private val arrowPx     = ARROW_DP      * dp

    // ─────────────────────────────── Paints ──────────────────────────────────

    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val bgPaint     = Paint().apply { color = 0xFF1A1A2E.toInt() }
    private val dimPaint    = Paint().apply { color = 0x66000000; style = Paint.Style.FILL }

    // Normal selection (amber)
    private val selBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFFFFD54F.toInt(); strokeWidth = 3.5f * dp
    }

    // Edge handles
    private val handleFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFFFD54F.toInt()
    }
    private val handleFillActivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFFFF6F00.toInt()
    }
    private val handleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFFFFFFFF.toInt(); strokeWidth = 2f * dp
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xFF1A1A2E.toInt()
    }
    private val lockedLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFF555577.toInt(); strokeWidth = 2f * dp
        pathEffect = DashPathEffect(floatArrayOf(6f * dp, 5f * dp), 0f)
    }

    // Swap mode — source frame (solid teal border + blue tint overlay)
    private val swapSourceBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFF4FC3F7.toInt(); strokeWidth = 5f * dp
    }
    private val swapLiftPaint = Paint().apply {
        color = 0x334FC3F7; style = Paint.Style.FILL
    }
    // Swap mode — target frames (dashed teal border)
    private val swapTargetBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; color = 0xFF4FC3F7.toInt(); strokeWidth = 2.5f * dp
        pathEffect = DashPathEffect(floatArrayOf(8f * dp, 4f * dp), 0f)
    }

    // Hint label
    private val hintBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL; color = 0xCC1A1A2E.toInt()
    }
    private val hintTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFD54F.toInt(); textSize = 12.5f * dp; textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    // ─────────────────────────────── State ───────────────────────────────────

    private val normFrames = mutableListOf<FrameLayout>()
    val cells = mutableListOf<CollageCell>()

    // Unified selection (image pan + resize handles)
    private var selectedIdx = -1
    private val frameEdgeHandles = mutableListOf<FrameEdgeHandle>()
    private var activeHandleIdx  = -1

    // Swap state
    private var swapSourceIdx      = -1   // >=0 while in swap mode
    private var longPressJustFired = false // suppress the ACTION_UP that ends a long press

    private var currentTemplate: CollageLayoutTemplate? = null
    private var viewW = 0; private var viewH = 0

    // ─────────────────────────────── Touch tracking ───────────────────────────

    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var lastX = 0f; private var lastY = 0f
    private var isScaling = false

    private val scaleDetector = ScaleGestureDetector(context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(d: ScaleGestureDetector): Boolean {
                isScaling = true
                return selectedIdx >= 0 && swapSourceIdx < 0
            }
            override fun onScale(d: ScaleGestureDetector): Boolean {
                if (swapSourceIdx >= 0) return false
                val idx = selectedIdx
                if (idx < 0 || idx >= cells.size) return false
                val cell = cells[idx]
                val fac  = d.scaleFactor.coerceIn(0.5f, 2f)
                val px   = d.focusX - cell.frameRect.left
                val py   = d.focusY - cell.frameRect.top
                val vals = FloatArray(9).also { cell.imageMatrix.getValues(it) }
                if (vals[Matrix.MSCALE_X] * fac > cell.minScale * MAX_SCALE_MULT && fac > 1f) return true
                cell.imageMatrix.postScale(fac, fac, px, py)
                BitmapUtils.clampMatrix(cell)
                invalidate()
                return true
            }
            override fun onScaleEnd(d: ScaleGestureDetector) { isScaling = false }
        })

    /** Long press on any frame enters swap mode. */
    private val gestureDetector = GestureDetector(context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onLongPress(e: MotionEvent) {
                if (swapSourceIdx >= 0) return   // already in swap mode
                val hitIdx = cells.indexOfFirst { it.frameRect.contains(e.x, e.y) }
                if (hitIdx < 0) return
                swapSourceIdx      = hitIdx
                longPressJustFired = true
                // Clear normal selection so handles disappear during swap
                selectedIdx     = -1
                activeHandleIdx = -1
                frameEdgeHandles.clear()
                activePointerId = MotionEvent.INVALID_POINTER_ID
                performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                invalidate()
            }
        })

    private var lastTapTime  = 0L
    private var lastTapIndex = -1

    // ─────────────────────────────── Public API ───────────────────────────────

    fun loadLayout(template: CollageLayoutTemplate, loadedCells: List<CollageCell>) {
        currentTemplate = template
        normFrames.clear()
        normFrames.addAll(template.frames.map { it.copy() })
        cells.clear()
        cells.addAll(loadedCells)
        selectedIdx        = -1
        activeHandleIdx    = -1
        swapSourceIdx      = -1
        longPressJustFired = false
        frameEdgeHandles.clear()
        invalidate()
    }

    fun deselectAll() {
        selectedIdx        = -1
        activeHandleIdx    = -1
        swapSourceIdx      = -1
        longPressJustFired = false
        frameEdgeHandles.clear()
        invalidate()
    }

    fun resetSelectedImage() {
        val idx = selectedIdx; if (idx < 0) return
        BitmapUtils.initMatrix(cells[idx]); invalidate()
    }

    /** Zoom the selected frame's image by [factor] (e.g. 1.25 = zoom in, 0.8 = zoom out). */
    fun zoomSelectedImage(factor: Float) {
        val idx = selectedIdx; if (idx < 0) return
        val cell = cells[idx]
        val fr   = cell.frameRect
        val cx   = fr.width()  / 2f
        val cy   = fr.height() / 2f
        val vals = FloatArray(9).also { cell.imageMatrix.getValues(it) }
        if (vals[Matrix.MSCALE_X] * factor > cell.minScale * MAX_SCALE_MULT && factor > 1f) return
        cell.imageMatrix.postScale(factor, factor, cx, cy)
        BitmapUtils.clampMatrix(cell)
        invalidate()
    }

    fun toBitmap(): Bitmap {
        val bmp    = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val si = selectedIdx; selectedIdx = -1
        val ss = swapSourceIdx; swapSourceIdx = -1
        draw(canvas)
        selectedIdx   = si
        swapSourceIdx = ss
        return bmp
    }

    // ─────────────────────────────── Size changes ─────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        viewW = w; viewH = h
        rebuildPixelRects(reinit = true)
        if (selectedIdx >= 0) buildHandlesForSelected()
    }

    private fun rebuildPixelRects(reinit: Boolean) {
        if (viewW == 0 || viewH == 0) return
        cells.forEachIndexed { i, cell ->
            val nf = normFrames.getOrNull(i) ?: return@forEachIndexed
            cell.frameRect.set(BitmapUtils.frameToPixel(nf, viewW, viewH, gap))
            if (reinit) { BitmapUtils.initMatrix(cell); BitmapUtils.clampMatrix(cell) }
            else BitmapUtils.clampMatrix(cell)
        }
        invalidate()
    }

    // ─────────────────────────────── Edge-handle builder ─────────────────────

    private fun buildHandlesForSelected() {
        frameEdgeHandles.clear()
        val si = selectedIdx
        if (si < 0 || si >= normFrames.size) return

        val sf  = normFrames[si]
        val eps = 0.002f
        val edgeValues = floatArrayOf(sf.top, sf.right, sf.bottom, sf.left)

        for (side in 0..3) {
            val pos        = edgeValues[side]
            val isBoundary = pos < eps || pos > 1f - eps

            val neighbours = if (!isBoundary) {
                when (side) {
                    0 -> normFrames.indices.filter { it != si && abs(normFrames[it].bottom - pos) < eps }
                    1 -> normFrames.indices.filter { it != si && abs(normFrames[it].left   - pos) < eps }
                    2 -> normFrames.indices.filter { it != si && abs(normFrames[it].top    - pos) < eps }
                    3 -> normFrames.indices.filter { it != si && abs(normFrames[it].right  - pos) < eps }
                    else -> emptyList()
                }
            } else emptyList()

            val sameEdge = if (!isBoundary) {
                when (side) {
                    0 -> normFrames.indices.filter { it != si && abs(normFrames[it].top    - pos) < eps }
                    1 -> normFrames.indices.filter { it != si && abs(normFrames[it].right  - pos) < eps }
                    2 -> normFrames.indices.filter { it != si && abs(normFrames[it].bottom - pos) < eps }
                    3 -> normFrames.indices.filter { it != si && abs(normFrames[it].left   - pos) < eps }
                    else -> emptyList()
                }
            } else emptyList()

            val allSame = listOf(si) + sameEdge
            val (minN, maxN) = when (side) {
                0 -> {
                    val lo = neighbours.maxOfOrNull { normFrames[it].top    }?.plus(MIN_FRAME_NORM)
                        ?: (sf.bottom - MIN_FRAME_NORM)
                    val hi = allSame.minOf { normFrames[it].bottom - MIN_FRAME_NORM }
                    Pair(lo.coerceAtLeast(0f), hi.coerceAtMost(1f))
                }
                1 -> {
                    val lo = allSame.maxOf { normFrames[it].left + MIN_FRAME_NORM }
                    val hi = neighbours.minOfOrNull { normFrames[it].right  }?.minus(MIN_FRAME_NORM)
                        ?: (sf.left + MIN_FRAME_NORM)
                    Pair(lo.coerceAtLeast(0f), hi.coerceAtMost(1f))
                }
                2 -> {
                    val lo = allSame.maxOf { normFrames[it].top + MIN_FRAME_NORM }
                    val hi = neighbours.minOfOrNull { normFrames[it].bottom }?.minus(MIN_FRAME_NORM)
                        ?: (sf.top + MIN_FRAME_NORM)
                    Pair(lo.coerceAtLeast(0f), hi.coerceAtMost(1f))
                }
                else -> {
                    val lo = neighbours.maxOfOrNull { normFrames[it].left   }?.plus(MIN_FRAME_NORM)
                        ?: (sf.right - MIN_FRAME_NORM)
                    val hi = allSame.minOf { normFrames[it].right - MIN_FRAME_NORM }
                    Pair(lo.coerceAtLeast(0f), hi.coerceAtMost(1f))
                }
            }

            frameEdgeHandles.add(
                FrameEdgeHandle(
                    side             = side,
                    selectedIdx      = si,
                    neighbourIndices = neighbours,
                    sameEdgeIndices  = sameEdge,
                    isMovable        = !isBoundary && neighbours.isNotEmpty() && minN < maxN,
                    normalizedPos    = pos,
                    minNorm          = minN,
                    maxNorm          = maxN
                )
            )
        }
    }

    // ─────────────────────────────── Drawing ─────────────────────────────────

    override fun onDraw(canvas: Canvas) {
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        if (swapSourceIdx >= 0) {
            drawSwapMode(canvas)
        } else {
            cells.forEachIndexed { i, cell -> drawCell(canvas, cell, i == selectedIdx) }
            if (selectedIdx >= 0) drawResizeHandles(canvas)
//            drawHintLabel(canvas)
        }
    }

    /** Draw all cells with swap-mode highlights. */
    private fun drawSwapMode(canvas: Canvas) {
        cells.forEachIndexed { i, cell ->
            val fr   = cell.frameRect
            val path = Path().apply { addRoundRect(fr, cornerR, cornerR, Path.Direction.CW) }

            canvas.save(); canvas.clipPath(path)
            canvas.save()
            canvas.translate(fr.left, fr.top)
            canvas.drawBitmap(cell.bitmap, cell.imageMatrix, bitmapPaint)
            canvas.restore()
            // Tint source frame with a light blue overlay; others are clear
            if (i == swapSourceIdx) canvas.drawRect(fr, swapLiftPaint)
            canvas.restore()

            // Border: solid teal for source, dashed teal for targets
            if (i == swapSourceIdx) {
                canvas.drawRoundRect(fr, cornerR, cornerR, swapSourceBorderPaint)
            } else {
                canvas.drawRoundRect(fr, cornerR, cornerR, swapTargetBorderPaint)
            }
        }
        drawSwapHint(canvas)
    }

    private fun drawCell(canvas: Canvas, cell: CollageCell, isSelected: Boolean) {
        val fr   = cell.frameRect
        val path = Path().apply { addRoundRect(fr, cornerR, cornerR, Path.Direction.CW) }

        canvas.save(); canvas.clipPath(path)
        canvas.save()
        canvas.translate(fr.left, fr.top)
        canvas.drawBitmap(cell.bitmap, cell.imageMatrix, bitmapPaint)
        canvas.restore()
        if (selectedIdx >= 0 && !isSelected) canvas.drawRect(fr, dimPaint)
        canvas.restore()

        if (isSelected) canvas.drawRoundRect(fr, cornerR, cornerR, selBorderPaint)
    }

    private fun drawResizeHandles(canvas: Canvas) {
        val si = selectedIdx; if (si < 0) return
        val fr = cells.getOrNull(si)?.frameRect ?: return

        frameEdgeHandles.forEachIndexed { hi, handle ->
            if (!handle.isMovable) { drawLockedEdge(canvas, fr, handle.side); return@forEachIndexed }
            val (cx, cy) = handleCentre(fr, handle.side)
            val fill     = if (hi == activeHandleIdx) handleFillActivePaint else handleFillPaint
            canvas.drawCircle(cx, cy, edgeHandleR, fill)
            canvas.drawCircle(cx, cy, edgeHandleR, handleStrokePaint)
            drawArrow(canvas, cx, cy, handle.side)
        }
    }

    private fun handleCentre(fr: RectF, side: Int): Pair<Float, Float> = when (side) {
        0 -> (fr.left + fr.right) / 2f to fr.top
        1 -> fr.right to (fr.top + fr.bottom) / 2f
        2 -> (fr.left + fr.right) / 2f to fr.bottom
        else -> fr.left to (fr.top + fr.bottom) / 2f
    }

    private fun drawLockedEdge(canvas: Canvas, fr: RectF, side: Int) {
        when (side) {
            0 -> canvas.drawLine(fr.left, fr.top,    fr.right,  fr.top,    lockedLinePaint)
            1 -> canvas.drawLine(fr.right,fr.top,    fr.right,  fr.bottom, lockedLinePaint)
            2 -> canvas.drawLine(fr.left, fr.bottom, fr.right,  fr.bottom, lockedLinePaint)
            3 -> canvas.drawLine(fr.left, fr.top,    fr.left,   fr.bottom, lockedLinePaint)
        }
    }

    private fun drawArrow(canvas: Canvas, cx: Float, cy: Float, side: Int) {
        val a = arrowPx; val path = Path()
        if (side == 0 || side == 2) {
            path.moveTo(cx,     cy - a * 0.4f); path.lineTo(cx - a, cy - a * 2.2f); path.lineTo(cx + a, cy - a * 2.2f); path.close()
            path.moveTo(cx,     cy + a * 0.4f); path.lineTo(cx - a, cy + a * 2.2f); path.lineTo(cx + a, cy + a * 2.2f); path.close()
        } else {
            path.moveTo(cx - a * 0.4f, cy); path.lineTo(cx - a * 2.2f, cy - a); path.lineTo(cx - a * 2.2f, cy + a); path.close()
            path.moveTo(cx + a * 0.4f, cy); path.lineTo(cx + a * 2.2f, cy - a); path.lineTo(cx + a * 2.2f, cy + a); path.close()
        }
        canvas.drawPath(path, arrowPaint)
    }

    private fun drawHintLabel(canvas: Canvas) {
        if (selectedIdx >= 0) return
        val text = ""
        val pad  = 9f * dp
        val tw   = hintTextPaint.measureText(text)
        val l    = maxOf(pad, (width - tw) / 2f - pad)
        val t    = 10f * dp
        val r    = minOf(width - pad, l + tw + pad * 2)
        val b    = t + hintTextPaint.textSize + pad
        canvas.drawRoundRect(l, t, r, b, 8f * dp, 8f * dp, hintBgPaint)
        canvas.drawText(text, width / 2f, b - pad * 0.5f, hintTextPaint)
    }

    private fun drawSwapHint(canvas: Canvas) {
        val text = "Tap another frame to swap"
        val pad  = 9f * dp
        val tw   = hintTextPaint.measureText(text)
        val l    = maxOf(pad, (width - tw) / 2f - pad)
        val b    = height - 10f * dp
        val t    = b - hintTextPaint.textSize - pad
        val r    = minOf(width - pad, l + tw + pad * 2)
        canvas.drawRoundRect(l, t, r, b, 8f * dp, 8f * dp, hintBgPaint)
        canvas.drawText(text, width / 2f, b - pad * 0.5f, hintTextPaint)
    }

    // ─────────────────────────────── Touch ───────────────────────────────────

    override fun onTouchEvent(event: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(event)

        // If in swap mode, handle separately
        if (swapSourceIdx >= 0) return handleSwapTouch(event)

        scaleDetector.onTouchEvent(event)

        when (event.actionMasked) {

            MotionEvent.ACTION_DOWN -> {
                val x = event.x; val y = event.y

                // 1. Try to hit an edge handle on the currently selected frame
                val hi = findHandleHit(x, y)
                if (hi >= 0) {
                    activeHandleIdx = hi
                    lastX = x; lastY = y
                    activePointerId = event.getPointerId(0)
                    invalidate(); return true
                }

                // 2. Check frame hit
                val hitIdx = cells.indexOfFirst { it.frameRect.contains(x, y) }

                // Double-tap on selected frame → reset image
                val now = System.currentTimeMillis()
                if (hitIdx >= 0 && hitIdx == selectedIdx && hitIdx == lastTapIndex && now - lastTapTime < 350) {
                    BitmapUtils.initMatrix(cells[hitIdx]); BitmapUtils.clampMatrix(cells[hitIdx])
                    invalidate(); lastTapTime = 0; lastTapIndex = -1; return true
                }
                lastTapTime = now; lastTapIndex = hitIdx

                if (hitIdx >= 0) {
                    if (hitIdx != selectedIdx) { selectedIdx = hitIdx; buildHandlesForSelected() }
                    lastX = x; lastY = y
                    activePointerId = event.getPointerId(0)
                } else {
                    selectedIdx = -1; frameEdgeHandles.clear()
                }
                activeHandleIdx = -1; invalidate()
            }

            MotionEvent.ACTION_MOVE -> {
                if (activeHandleIdx >= 0 && event.pointerCount == 1) {
                    val pIdx = event.findPointerIndex(activePointerId); if (pIdx < 0) return true
                    applyHandleDrag(activeHandleIdx, event.getX(pIdx) - lastX, event.getY(pIdx) - lastY)
                    lastX = event.getX(pIdx); lastY = event.getY(pIdx)
                } else if (!isScaling && event.pointerCount == 1 && selectedIdx >= 0 && activeHandleIdx < 0) {
                    val pIdx = event.findPointerIndex(activePointerId); if (pIdx < 0) return true
                    cells[selectedIdx].imageMatrix.postTranslate(event.getX(pIdx) - lastX, event.getY(pIdx) - lastY)
                    BitmapUtils.clampMatrix(cells[selectedIdx])
                    lastX = event.getX(pIdx); lastY = event.getY(pIdx); invalidate()
                }
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val pId = event.getPointerId(event.actionIndex)
                if (pId == activePointerId) {
                    val ni = if (event.actionIndex == 0) 1 else 0
                    activePointerId = event.getPointerId(ni)
                    lastX = event.getX(ni); lastY = event.getY(ni)
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (activeHandleIdx >= 0) {
                    frameEdgeHandles.getOrNull(activeHandleIdx)?.let { h ->
                        (listOf(h.selectedIdx) + h.neighbourIndices + h.sameEdgeIndices).distinct()
                            .forEach { idx -> cells.getOrNull(idx)?.let { BitmapUtils.initMatrix(it); BitmapUtils.clampMatrix(it) } }
                    }
                    buildHandlesForSelected(); invalidate()
                }
                activeHandleIdx = -1; activePointerId = MotionEvent.INVALID_POINTER_ID; isScaling = false
            }
        }
        return true
    }

    /**
     * Touch handler while in swap mode.
     *
     * The first ACTION_UP after long press fires with [longPressJustFired] = true — skip it.
     * The next ACTION_UP on a different frame performs the swap.
     * Tapping the source frame or gap cancels swap mode.
     */
    private fun handleSwapTouch(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_UP -> {
                if (longPressJustFired) {
                    longPressJustFired = false   // ignore the lift that ended the long press
                    return true
                }
                val x = event.x; val y = event.y
                val hitIdx = cells.indexOfFirst { it.frameRect.contains(x, y) }
                if (hitIdx >= 0 && hitIdx != swapSourceIdx) {
                    swapImages(swapSourceIdx, hitIdx)
                }
                swapSourceIdx = -1; invalidate()
            }
            MotionEvent.ACTION_CANCEL -> {
                swapSourceIdx = -1; longPressJustFired = false; invalidate()
            }
        }
        return true
    }

    /** Swap the bitmaps of two cells and re-fit both images. */
    private fun swapImages(aIdx: Int, bIdx: Int) {
        val cellA = cells[aIdx]; val cellB = cells[bIdx]
        val tmp = cellA.bitmap
        cellA.bitmap = cellB.bitmap
        cellB.bitmap = tmp
        BitmapUtils.initMatrix(cellA); BitmapUtils.clampMatrix(cellA)
        BitmapUtils.initMatrix(cellB); BitmapUtils.clampMatrix(cellB)
    }

    /** Hit-test each movable handle's circular zone. Returns handle index or -1. */
    private fun findHandleHit(x: Float, y: Float): Int {
        val fr = cells.getOrNull(selectedIdx)?.frameRect ?: return -1
        var best = -1; var bestD = Float.MAX_VALUE
        frameEdgeHandles.forEachIndexed { hi, h ->
            if (!h.isMovable) return@forEachIndexed
            val (cx, cy) = handleCentre(fr, h.side)
            val d = hypot(x - cx, y - cy)
            if (d <= edgeHitPx && d < bestD) { bestD = d; best = hi }
        }
        return best
    }

    private fun applyHandleDrag(hi: Int, dx: Float, dy: Float) {
        val handle = frameEdgeHandles.getOrNull(hi) ?: return
        val si     = handle.selectedIdx
        val delta  = if (handle.side == 0 || handle.side == 2) dy / viewH else dx / viewW
        val newPos = (handle.normalizedPos + delta).coerceIn(handle.minNorm, handle.maxNorm)
        handle.normalizedPos = newPos
        val sf = normFrames.getOrNull(si) ?: return
        when (handle.side) {
            0 -> { sf.top    = newPos; handle.sameEdgeIndices.forEach { normFrames.getOrNull(it)?.top    = newPos }; handle.neighbourIndices.forEach { normFrames.getOrNull(it)?.bottom = newPos } }
            1 -> { sf.right  = newPos; handle.sameEdgeIndices.forEach { normFrames.getOrNull(it)?.right  = newPos }; handle.neighbourIndices.forEach { normFrames.getOrNull(it)?.left   = newPos } }
            2 -> { sf.bottom = newPos; handle.sameEdgeIndices.forEach { normFrames.getOrNull(it)?.bottom = newPos }; handle.neighbourIndices.forEach { normFrames.getOrNull(it)?.top    = newPos } }
            3 -> { sf.left   = newPos; handle.sameEdgeIndices.forEach { normFrames.getOrNull(it)?.left   = newPos }; handle.neighbourIndices.forEach { normFrames.getOrNull(it)?.right  = newPos } }
        }
        (listOf(si) + handle.neighbourIndices + handle.sameEdgeIndices).distinct().forEach { idx ->
            normFrames.getOrNull(idx)?.let { cells.getOrNull(idx)?.frameRect?.set(BitmapUtils.frameToPixel(it, viewW, viewH, gap)) }
        }
        invalidate()
    }

    // ─────────────────────────────── Util ────────────────────────────────────

    private fun hypot(dx: Float, dy: Float) = sqrt(dx * dx + dy * dy)
}
