package com.example.kksl

import com.example.kksl.data.domain.Categoriser
import com.example.kksl.data.local.FileAssetReader
import com.example.kksl.data.repository.CategoryRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class CategoriserTest {

    private lateinit var categoriser: Categoriser

    @Before
    fun setup() = runBlocking {
        val assetsDir = if (File("app/src/main/assets").exists()) File("app/src/main/assets") else File("src/main/assets")
        val assetReader = FileAssetReader(assetsDir)
        val categoryRepo = CategoryRepository(assetReader)
        val cats = categoryRepo.getCategoriesAndKeywords()
        categoriser = Categoriser(cats)
    }

    @Test
    fun testCategoriserMatches() {
        val testCases = listOf(
            "NAIVAS SUPERMARKET WESTLANDS" to "groceries",
            "KPLC PREPAID TOKEN" to "utilities",
            "SAFARICOM AIRTIME TOPUP" to "airtime_data",
            "UBER TRIP NAIROBI" to "transport",
            "Chicken Inn Westlands" to "eating_out",
            "Java House Kilimani" to "eating_out",
            "Total Energies Thika Road" to "transport",
            "Kenya Airways" to "travel",
            "booking.com" to "travel",
            "Equity Bank Transfer" to "transfers",
            "M-PESA WITHDRAW CHARGE" to "fees",
            "School fee" to "education",
            "Rent June" to "rent_housing",
            "Sportpesa" to "betting",
            "Mobile money deposit" to null,
            "Share" to null
        )

        testCases.forEach { (input, expectedCategory) ->
            val match = categoriser.categorise(input)
            if (expectedCategory == null) {
                assertNull("Expected null for '$input', got '${match?.categoryId}'", match)
            } else {
                assertNotNull("Expected category '$expectedCategory' for '$input', got null", match)
                assertEquals("Mismatch for '$input'", expectedCategory, match?.categoryId)
            }
        }
    }

    @Test
    fun testCategoriserPerformance() {
        val descriptions = (1..1000).map { i ->
            when (i % 5) {
                0 -> "NAIVAS SUPERMARKET WESTLANDS STORE $i"
                1 -> "KPLC PREPAID TOKEN TRANSACTION $i"
                2 -> "UBER TRIP NAIROBI $i"
                3 -> "JAVA HOUSE KILIMANI $i"
                else -> "UNMATCHED MERCHANT $i"
            }
        }

        val startTime = System.currentTimeMillis()
        descriptions.forEach { categoriser.categorise(it) }
        val duration = System.currentTimeMillis() - startTime

        assertTrue("1,000 categorisations took ${duration}ms, expected < 100ms", duration < 100)
    }
}
