package com.photocollage

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.photocollage.adapter.LayoutAdapter
import com.photocollage.model.CollageLayoutTemplate
import com.photocollage.util.CollageLayoutGenerator

class LayoutSelectorActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_URIS = "extra_uris"
        const val EXTRA_LAYOUT_ID = "extra_layout_id"
    }

    private lateinit var uris: ArrayList<Uri>
    private var selectedTemplate: CollageLayoutTemplate? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_layout_selector)

        uris = intent.getParcelableArrayListExtra(EXTRA_URIS) ?: run {
            finish(); return
        }

        val count = uris.size
        val templates = CollageLayoutGenerator.getLayouts(count)

        // Header
        findViewById<TextView>(R.id.tvPhotoCount).text =
            "$count photo${if (count > 1) "s" else ""} selected"

        // RecyclerView
        val rv = findViewById<RecyclerView>(R.id.rvLayouts)
        rv.layoutManager = GridLayoutManager(this, 2)
        rv.adapter = LayoutAdapter(templates) { tmpl ->
            selectedTemplate = tmpl
            updateNextButton()
        }

        // Auto-select first
        selectedTemplate = templates.firstOrNull()
        updateNextButton()

        // Next button
        findViewById<MaterialButton>(R.id.btnNext).setOnClickListener {
            val tmpl = selectedTemplate ?: run {
                Snackbar.make(it, "Please select a layout", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, CollageEditorActivity::class.java).apply {
                putParcelableArrayListExtra(CollageEditorActivity.EXTRA_URIS, uris)
                putExtra(CollageEditorActivity.EXTRA_LAYOUT_ID, tmpl.id)
                putExtra(CollageEditorActivity.EXTRA_IMAGE_COUNT, count)
            }
            startActivity(intent)
        }

        // Back
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Choose Layout"
    }

    private fun updateNextButton() {
        val btn = findViewById<MaterialButton>(R.id.btnNext)
        btn.isEnabled = selectedTemplate != null
    }

    override fun onSupportNavigateUp(): Boolean { onBackPressedDispatcher.onBackPressed(); return true }
}
