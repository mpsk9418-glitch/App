package com.example.apkanalyzer

import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class CodeViewerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val path = intent.getStringExtra(EXTRA_FILE_PATH)
        val content = if (path != null) {
            runCatching { File(path).readText() }.getOrDefault("File padhi nahi ja saki")
        } else {
            "File path nahi mila"
        }

        val textView = TextView(this).apply {
            text = content
            setPadding(24, 24, 24, 24)
            typeface = android.graphics.Typeface.MONOSPACE
            textSize = 12f
            setTextIsSelectable(true)
        }

        val scrollView = ScrollView(this)
        scrollView.addView(textView)
        setContentView(scrollView)

        title = path?.let { File(it).name } ?: "Code"
    }
}
