package com.photocollage.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import com.photocollage.model.CollageCell
import com.photocollage.model.FrameLayout

object BitmapUtils {

    private const val MAX_DIMENSION = 1200

    fun loadBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
            val scale = calculateInSampleSize(opts, MAX_DIMENSION, MAX_DIMENSION)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = scale }
            var bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null
            bmp = rotateIfNeeded(context, uri, bmp)
            bmp
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun calculateInSampleSize(opts: BitmapFactory.Options, reqW: Int, reqH: Int): Int {
        val (w, h) = opts.outWidth to opts.outHeight
        var s = 1
        if (w > reqW || h > reqH) {
            val hw = w / 2; val hh = h / 2
            while (hw / s > reqW && hh / s > reqH) s *= 2
        }
        return s
    }

    private fun rotateIfNeeded(context: Context, uri: Uri, bmp: Bitmap): Bitmap {
        return try {
            val exif = context.contentResolver.openInputStream(uri)?.use { ExifInterface(it) } ?: return bmp
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) return bmp
            val m = Matrix().apply { postRotate(degrees) }
            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
        } catch (e: Exception) { bmp }
    }

    /** Convert normalized FrameLayout to pixel RectF with gap insets. */
    fun frameToPixel(frame: FrameLayout, vw: Int, vh: Int, gap: Float): RectF {
        val hg = gap / 2f
        return RectF(
            frame.left  * vw + hg,
            frame.top   * vh + hg,
            frame.right * vw - hg,
            frame.bottom* vh - hg
        )
    }

    /** Center-crop: scale bitmap to fill frameRect, centered. */
    fun initMatrix(cell: CollageCell) {
        val bW = cell.bitmap.width.toFloat()
        val bH = cell.bitmap.height.toFloat()
        val fW = cell.frameRect.width()
        val fH = cell.frameRect.height()
        val scale = maxOf(fW / bW, fH / bH)
        val dx = (fW - bW * scale) / 2f
        val dy = (fH - bH * scale) / 2f
        cell.imageMatrix.setScale(scale, scale)
        cell.imageMatrix.postTranslate(dx, dy)
    }

    /** Clamp matrix so image always covers frame with no empty edges. */
    fun clampMatrix(cell: CollageCell) {
        val vals = FloatArray(9)
        cell.imageMatrix.getValues(vals)

        var scale = vals[Matrix.MSCALE_X]
        var tx    = vals[Matrix.MTRANS_X]
        var ty    = vals[Matrix.MTRANS_Y]

        val fW = cell.frameRect.width()
        val fH = cell.frameRect.height()
        val bW = cell.bitmap.width.toFloat()
        val bH = cell.bitmap.height.toFloat()

        val minS = maxOf(fW / bW, fH / bH)
        if (scale < minS) {
            scale = minS
            tx = (fW - bW * scale) / 2f
            ty = (fH - bH * scale) / 2f
            vals[Matrix.MSCALE_X] = scale; vals[Matrix.MSCALE_Y] = scale
            vals[Matrix.MTRANS_X] = tx;    vals[Matrix.MTRANS_Y] = ty
            cell.imageMatrix.setValues(vals)
            return
        }

        val sW = bW * scale; val sH = bH * scale
        tx = tx.coerceAtMost(0f).coerceAtLeast(fW - sW)
        ty = ty.coerceAtMost(0f).coerceAtLeast(fH - sH)

        vals[Matrix.MTRANS_X] = tx; vals[Matrix.MTRANS_Y] = ty
        cell.imageMatrix.setValues(vals)
    }
}
