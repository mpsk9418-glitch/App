package com.example.apkanalyzer

import java.io.File

object CodeAnalyzer {

    data class FileResult(
        val relativePath: String,
        val tags: List<String>
    )

    private val PATTERNS: Map<String, List<Regex>> = mapOf(
        "login" to listOf(
            "login", "signin", "sign_in", "authenticate", "password", "username"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "dashboard" to listOf(
            "dashboard", "homeactivity", "mainactivity"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "root_detection" to listOf(
            "isrooted", "rootbeer", "/system/bin/su", "test-keys", "magisk"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "ssl_pinning" to listOf(
            "certificatepinner", "x509trustmanager", "checkservertrusted"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "license_check" to listOf(
            "getpackageinfo", "get_signatures", "signingcertificatehistory"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "anti_debug" to listOf(
            "isdebuggerconnected", "debug.waitfordebugger"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "emulator_check" to listOf(
            "goldfish", "genymotion", "build.fingerprint", "ranchu"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "network" to listOf(
            "httpurlconnection", "okhttpclient", "retrofit"
        ).map { Regex(it, RegexOption.IGNORE_CASE) },

        "file_access" to listOf(
            "openfileinput", "openfileoutput", "assets.open", "new file("
        ).map { Regex(it, RegexOption.IGNORE_CASE) }
    )

    fun analyzeFolder(sourcesRoot: File): List<FileResult> {
        val results = mutableListOf<FileResult>()
        if (!sourcesRoot.exists()) return results

        sourcesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "java" }
            .forEach { file ->
                val tags = scanFile(file)
                if (tags.isNotEmpty()) {
                    results.add(
                        FileResult(
                            relativePath = file.relativeTo(sourcesRoot).path,
                            tags = tags
                        )
                    )
                }
            }
        return results
    }

    private fun scanFile(file: File): List<String> {
        val text = runCatching { file.readText() }.getOrDefault("")
        val matched = mutableListOf<String>()
        for ((category, patterns) in PATTERNS) {
            if (patterns.any { it.containsMatchIn(text) }) {
                matched.add(category)
            }
        }
        return matched
    }

    fun findLauncherActivity(manifestFile: File): String? {
        if (!manifestFile.exists()) return null
        val text = manifestFile.readText()
        val activityBlocks = Regex(
            "<activity[^>]*android:name=\"([^\"]+)\"[^>]*>(.*?)</activity>",
            setOf(RegexOption.DOT_MATCHES_ALL)
        )
        for (match in activityBlocks.findAll(text)) {
            val (name, body) = match.destructured
            if (body.contains("LAUNCHER")) return name
        }
        return null
    }
}
