package com.photocollage

import android.content.ContentValues
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.photocollage.model.CollageCell
import com.photocollage.model.CollageLayoutTemplate
import com.photocollage.util.BitmapUtils
import com.photocollage.util.CollageLayoutGenerator
import com.photocollage.view.CollageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CollageEditorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_URIS        = "extra_uris"
        const val EXTRA_LAYOUT_ID   = "extra_layout_id"
        const val EXTRA_IMAGE_COUNT = "extra_image_count"
    }

    private lateinit var collageView: CollageView
    private lateinit var progress: CircularProgressIndicator
    private lateinit var fabSave: ExtendedFloatingActionButton
    private lateinit var bottomNav: BottomNavigationView

    private lateinit var uris: ArrayList<Uri>
    private var layoutId: Int = 0
    private var imageCount: Int = 0
    private var currentTemplate: CollageLayoutTemplate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_collage_editor)

        collageView = findViewById(R.id.collageView)
        progress    = findViewById(R.id.progressBar)
        fabSave     = findViewById(R.id.fabSave)
        bottomNav   = findViewById(R.id.bottomNav)

        uris       = intent.getParcelableArrayListExtra(EXTRA_URIS) ?: run { finish(); return }
        layoutId   = intent.getIntExtra(EXTRA_LAYOUT_ID, 0)
        imageCount = intent.getIntExtra(EXTRA_IMAGE_COUNT, uris.size)

        supportActionBar?.title = "Edit Collage"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupBottomNav()
        fabSave.setOnClickListener { saveCollage() }
        loadCollage()
    }

    // ── Bottom navigation ────────────────────────────────────────────────────

    private fun setupBottomNav() {
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.action_zoom_in -> {
                    collageView.zoomSelectedImage(1.25f); true
                }
                R.id.action_zoom_out -> {
                    collageView.zoomSelectedImage(0.8f); true
                }
                R.id.action_reset -> {
                    collageView.resetSelectedImage()
                    Toast.makeText(this, "Image reset to center", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_deselect -> {
                    collageView.deselectAll()
                    true
                }
                R.id.action_save -> {
                    saveCollage(); true
                }
                else -> false
            }
        }
    }

    // ── Load collage ─────────────────────────────────────────────────────────

    private fun loadCollage() {
        val templates = CollageLayoutGenerator.getLayouts(imageCount)
        val template  = templates.find { it.id == layoutId } ?: templates.firstOrNull() ?: return
        currentTemplate = template

        showLoading(true)
        lifecycleScope.launch {
            val bitmaps = withContext(Dispatchers.IO) {
                uris.map { uri -> BitmapUtils.loadBitmap(this@CollageEditorActivity, uri) }
            }

            collageView.post {
                if (collageView.width == 0 || collageView.height == 0) {
                    collageView.viewTreeObserver.addOnGlobalLayoutListener(
                        object : android.view.ViewTreeObserver.OnGlobalLayoutListener {
                            override fun onGlobalLayout() {
                                collageView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                                buildAndLoad(template, bitmaps)
                            }
                        })
                } else {
                    buildAndLoad(template, bitmaps)
                }
            }
        }
    }

    private fun buildAndLoad(template: CollageLayoutTemplate, bitmaps: List<Bitmap?>) {
        val cells = mutableListOf<CollageCell>()
        uris.zip(bitmaps).zip(template.frames).forEach { (pair, frame) ->
            val (uri, bmp) = pair
            val bitmap = bmp ?: return@forEach
            val rect = BitmapUtils.frameToPixel(frame, collageView.width, collageView.height, collageView.gap)
            val cell = CollageCell(uri, bitmap, rect)
            BitmapUtils.initMatrix(cell)
            BitmapUtils.clampMatrix(cell)
            cells.add(cell)
        }
        collageView.loadLayout(template, cells)
        showLoading(false)
    }

    private fun showLoading(show: Boolean) {
        progress.visibility    = if (show) View.VISIBLE else View.GONE
        collageView.visibility = if (show) View.INVISIBLE else View.VISIBLE
        fabSave.isEnabled      = !show
    }

    // ── Save ─────────────────────────────────────────────────────────────────

    private fun saveCollage() {
        showLoading(true)
        lifecycleScope.launch {
            val saved = withContext(Dispatchers.IO) {
                try {
                    val bitmap = collageView.toBitmap()
                    val cv = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, "collage_${System.currentTimeMillis()}.jpg")
                        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                        put(MediaStore.Images.Media.RELATIVE_PATH,
                            Environment.DIRECTORY_PICTURES + "/PhotoCollage")
                    }
                    val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv)
                    uri?.let { u ->
                        contentResolver.openOutputStream(u)?.use { os ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, os)
                        }
                    }
                    uri != null
                } catch (e: Exception) { e.printStackTrace(); false }
            }
            showLoading(false)
            Toast.makeText(
                this@CollageEditorActivity,
                if (saved) "✓ Saved to Pictures/PhotoCollage" else "Save failed",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed(); return true
    }
}
