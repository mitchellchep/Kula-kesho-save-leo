package com.example.kksl.data.repository

import com.example.kksl.data.local.AssetReader
import com.example.kksl.data.model.json.CategoriesAndKeywords
import com.example.kksl.data.model.json.CategoryItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class CategoryRepository(private val assetReader: AssetReader) {

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var cachedData: CategoriesAndKeywords? = null

    suspend fun getCategoriesAndKeywords(): CategoriesAndKeywords {
        cachedData?.let { return it }
        return mutex.withLock {
            cachedData?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                try {
                    val text = assetReader.readAsset("data/categories_and_keywords.json")
                    json.decodeFromString<CategoriesAndKeywords>(text)
                } catch (e: Exception) {
                    println("Warning: Failed to load categories asset: ${e.message}")
                    CategoriesAndKeywords()
                }
            }
            cachedData = loaded
            loaded
        }
    }

    suspend fun getCategoryById(id: String): CategoryItem? {
        return getCategoriesAndKeywords().categories.firstOrNull { it.id == id }
    }
}
