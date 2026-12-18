package com.example.apkanalyzer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.apkanalyzer.CodeAnalyzer.FileResult

class FileAdapter(
    private val items: List<FileResult>,
    private val onClick: (FileResult) -> Unit
) : RecyclerView.Adapter<FileAdapter.ViewHolder>() {

    class ViewHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        val name: android.widget.TextView = view.findViewById(R.id.txtFileName)
        val tags: android.widget.TextView = view.findViewById(R.id.txtTags)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.name.text = item.relativePath
        holder.tags.text = item.tags.joinToString("   ") { tag -> labelFor(tag) }
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount() = items.size

    private fun labelFor(tag: String): String = when (tag) {
        "login" -> "🔑 Login"
        "dashboard" -> "🏠 Dashboard"
        "root_detection" -> "🛡 Root Detection"
        "ssl_pinning" -> "🔒 SSL Pinning"
        "license_check" -> "📋 License Check"
        "anti_debug" -> "🚫 Anti-Debug"
        "emulator_check" -> "📱 Emulator Check"
        "network" -> "🌐 Network"
        "file_access" -> "📁 File Access"
        else -> tag
    }
}
