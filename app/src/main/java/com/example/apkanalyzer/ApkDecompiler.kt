package com.example.apkanalyzer

import jadx.api.JadxArgs
import jadx.api.JadxDecompiler
import java.io.File

object ApkDecompiler {

    fun decompile(apkFile: File, outputDir: File): File {
        if (!outputDir.exists()) outputDir.mkdirs()

        val args = JadxArgs().apply {
            setInputFile(apkFile)
            this.outDir = outputDir
            isSkipResources = false
            threadsCount = 2
        }

        JadxDecompiler(args).use { jadx ->
            jadx.load()
            jadx.save()
        }

        return File(outputDir, "sources")
    }

    fun manifestFile(outputDir: File): File {
        return File(outputDir, "resources/AndroidManifest.xml")
    }
}
