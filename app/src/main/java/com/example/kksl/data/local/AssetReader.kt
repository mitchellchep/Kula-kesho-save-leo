package com.example.kksl.data.local

import android.content.Context
import java.io.File

interface AssetReader {
    fun readAsset(path: String): String
}

class AndroidAssetReader(private val context: Context) : AssetReader {
    override fun readAsset(path: String): String {
        return context.assets.open(path).bufferedReader().use { it.readText() }
    }
}

class FileAssetReader(private val rootDir: File) : AssetReader {
    override fun readAsset(path: String): String {
        val file = File(rootDir, path)
        return file.readText()
    }
}

class StringAssetReader(private val assetsMap: Map<String, String>) : AssetReader {
    override fun readAsset(path: String): String {
        return assetsMap[path] ?: error("Asset not found: $path")
    }
}
