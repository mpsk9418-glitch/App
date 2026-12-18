package com.example.apkanalyzer

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var txtStatus: TextView
    private lateinit var txtLauncher: TextView
    private lateinit var recycler: RecyclerView

    private val pickApkLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) handleApk(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtStatus = findViewById(R.id.txtStatus)
        txtLauncher = findViewById(R.id.txtLauncher)
        recycler = findViewById(R.id.recyclerResults)
        recycler.layoutManager = LinearLayoutManager(this)

        findViewById<Button>(R.id.btnPickApk).setOnClickListener {
            pickApkLauncher.launch("*/*")
        }
    }

    private fun handleApk(uri: Uri) {
        txtStatus.text = "Status: APK copy ho raha hai..."

        CoroutineScope(Dispatchers.Main).launch {
            val apkFile = withContext(Dispatchers.IO) { copyUriToFile(uri) }
            if (apkFile == null) {
                Toast.makeText(this@MainActivity, "File padhne mein dikkat aayi", Toast.LENGTH_SHORT).show()
                return@launch
            }

            txtStatus.text = "Status: Decompile ho raha hai... (bada APK ho to time lagega)"

            val outputDir = File(cacheDir, "decompiled_${apkFile.nameWithoutExtension}")

            val (sourcesDir, manifestFile, results) = withContext(Dispatchers.IO) {
                val sources = ApkDecompiler.decompile(apkFile, outputDir)
                val manifest = ApkDecompiler.manifestFile(outputDir)
                val analyzed = CodeAnalyzer.analyzeFolder(sources)
                Triple(sources, manifest, analyzed)
            }

            val launcher = withContext(Dispatchers.IO) {
                CodeAnalyzer.findLauncherActivity(manifestFile)
            }

            txtStatus.text = "Status: Mukammal. ${results.size} relevant files mile."
            txtLauncher.text = if (launcher != null)
                "Pehli khulne wali Activity: $launcher"
            else
                "Launcher activity nahi mil saki"

            recycler.adapter = FileAdapter(results) { fileResult ->
                val codeFile = File(sourcesDir, fileResult.relativePath)
                openCodeViewer(codeFile)
            }
        }
    }

    private fun openCodeViewer(codeFile: File) {
        val intent = Intent(this, CodeViewerActivity::class.java)
        intent.putExtra(CodeViewerActivity.EXTRA_FILE_PATH, codeFile.absolutePath)
        startActivity(intent)
    }

    private fun copyUriToFile(uri: Uri): File? {
        return try {
            val input = contentResolver.openInputStream(uri) ?: return null
            val outFile = File(cacheDir, "input_${System.currentTimeMillis()}.apk")
            input.use { inp ->
                outFile.outputStream().use { out -> inp.copyTo(out) }
            }
            outFile
        } catch (e: Exception) {
            null
        }
    }
}
