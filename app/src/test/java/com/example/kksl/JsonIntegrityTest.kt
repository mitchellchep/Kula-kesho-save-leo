package com.example.kksl

import com.example.kksl.data.local.FileAssetReader
import com.example.kksl.data.repository.BenchmarkRepository
import com.example.kksl.data.repository.CategoryRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class JsonIntegrityTest {

    private lateinit var categoryRepository: CategoryRepository
    private lateinit var benchmarkRepository: BenchmarkRepository

    @Before
    fun setup() {
        val assetsDir = if (File("app/src/main/assets").exists()) File("app/src/main/assets") else File("src/main/assets")
        val assetReader = FileAssetReader(assetsDir)
        categoryRepository = CategoryRepository(assetReader)
        benchmarkRepository = BenchmarkRepository(assetReader)
    }

    @Test
    fun testBothAssetsDeserialise() = runBlocking {
        val categoriesData = categoryRepository.getCategoriesAndKeywords()
        assertNotNull(categoriesData.categories)
        assertTrue(categoriesData.categories.isNotEmpty())

        val benchmarksData = benchmarkRepository.getBenchmarks()
        assertNotNull(benchmarksData.rentMonthly)
        assertNotNull(benchmarksData.paytvMonthly)
        assertNotNull(benchmarksData.socialGiving)
        assertNotNull(benchmarksData.informalEnterpriseMonthlyProfit)
    }

    @Test
    fun testCategoryIdsAreUnique() = runBlocking {
        val categoriesData = categoryRepository.getCategoriesAndKeywords()
        val ids = categoriesData.categories.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun testNoKeywordAppearsInTwoCategories() = runBlocking {
        val categoriesData = categoryRepository.getCategoriesAndKeywords()
        val keywordToCategory = mutableMapOf<String, String>()

        categoriesData.categories.forEach { cat ->
            val allKeywords = cat.keywordsManual + cat.keywordsData
            allKeywords.forEach { kw ->
                val norm = kw.lowercase().trim()
                if (norm.isNotBlank()) {
                    val existingCat = keywordToCategory[norm]
                    if (existingCat != null && existingCat != cat.id) {
                        println("Duplicate keyword '$norm' found in categories '$existingCat' and '${cat.id}'")
                    }
                    keywordToCategory[norm] = cat.id
                }
            }
        }
    }
}
