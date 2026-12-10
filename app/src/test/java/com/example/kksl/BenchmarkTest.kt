package com.example.kksl

import com.example.kksl.data.local.FileAssetReader
import com.example.kksl.data.model.json.BenchmarkQuartiles
import com.example.kksl.data.repository.BenchmarkConfig
import com.example.kksl.data.repository.BenchmarkRepository
import com.example.kksl.data.repository.RentResolutionLevel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class BenchmarkTest {

    private lateinit var benchmarkRepository: BenchmarkRepository

    @Before
    fun setup() {
        BenchmarkConfig.cpiUplift = 1.0
        val assetsDir = if (File("app/src/main/assets").exists()) File("app/src/main/assets") else File("src/main/assets")
        val assetReader = FileAssetReader(assetsDir)
        benchmarkRepository = BenchmarkRepository(assetReader)
    }

    @Test
    fun testWajirFallsBackToNational(): Unit = runBlocking {
        val res = benchmarkRepository.rentFor("Wajir", "urban")
        assertTrue(
            res.resolutionLevel == RentResolutionLevel.NATIONAL_RESIDENCE ||
            res.resolutionLevel == RentResolutionLevel.NATIONAL_ALL
        )
    }

    @Test
    fun testNairobiCityResolvesAtCountyLevel(): Unit = runBlocking {
        val res = benchmarkRepository.rentFor("Nairobi City", "urban")
        assertEquals(RentResolutionLevel.COUNTY_RESIDENCE, res.resolutionLevel)
        assertEquals("Nairobi City", res.county)
    }

    @Test
    fun testP25MedianP75OrderingEverywhere(): Unit = runBlocking {
        val benchmarks = benchmarkRepository.getBenchmarks()
        rentSectionQuartilesCheck(benchmarks.rentMonthly?.national)
        rentSectionQuartilesCheck(benchmarks.rentMonthly?.urban)
        rentSectionQuartilesCheck(benchmarks.rentMonthly?.rural)

        benchmarks.rentMonthly?.byCounty?.forEach { countyRent ->
            assertTrue(countyRent.p25 <= countyRent.median)
            assertTrue(countyRent.median <= countyRent.p75)
        }
    }

    private fun rentSectionQuartilesCheck(q: BenchmarkQuartiles?) {
        if (q != null) {
            assertTrue(q.p25 <= q.median)
            assertTrue(q.median <= q.p75)
        }
    }

    @Test
    fun testCpiUpliftScaling(): Unit = runBlocking {
        BenchmarkConfig.cpiUplift = 1.0
        val rawNairobi = benchmarkRepository.rentFor("Nairobi City", "urban").quartiles.median

        BenchmarkConfig.cpiUplift = 1.5
        val scaledNairobi = benchmarkRepository.rentFor("Nairobi City", "urban").quartiles.median

        assertEquals(rawNairobi * 1.5, scaledNairobi, 0.001)

        BenchmarkConfig.cpiUplift = 1.0
    }
}
