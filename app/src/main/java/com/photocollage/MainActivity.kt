package com.photocollage

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.photocollage.util.CollageLayoutGenerator

class MainActivity : AppCompatActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openPicker() else
            Snackbar.make(window.decorView, "Storage permission required", Snackbar.LENGTH_LONG).show()
    }

    private val pickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isEmpty()) return@registerForActivityResult
        if (uris.size < 2) {
            Toast.makeText(this, "Please select at least 2 images", Toast.LENGTH_SHORT).show()
            return@registerForActivityResult
        }
        val limited = uris.take(15)
        if (uris.size > 15)
            Toast.makeText(this, "Only first 15 images used", Toast.LENGTH_SHORT).show()

        val count = limited.size
        val template = CollageLayoutGenerator.getLayouts(count).random()
        val intent = Intent(this, CollageEditorActivity::class.java).apply {
            putParcelableArrayListExtra(CollageEditorActivity.EXTRA_URIS, ArrayList(limited))
            putExtra(CollageEditorActivity.EXTRA_LAYOUT_ID, template.id)
            putExtra(CollageEditorActivity.EXTRA_IMAGE_COUNT, count)
        }
        startActivity(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<MaterialButton>(R.id.btnCreate).setOnClickListener {
            checkPermissionAndPick()
        }
    }

    private fun checkPermissionAndPick() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED ->
                openPicker()
            shouldShowRequestPermissionRationale(permission) ->
                Snackbar.make(window.decorView, "Need storage access to pick photos", Snackbar.LENGTH_INDEFINITE)
                    .setAction("Grant") { permissionLauncher.launch(permission) }.show()
            else -> permissionLauncher.launch(permission)
        }
    }

    private fun openPicker() = pickerLauncher.launch("image/*")
}
