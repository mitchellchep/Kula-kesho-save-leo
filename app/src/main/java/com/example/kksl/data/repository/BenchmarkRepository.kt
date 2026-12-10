package com.example.kksl.data.repository

import com.example.kksl.data.local.AssetReader
import com.example.kksl.data.model.json.BenchmarkQuartiles
import com.example.kksl.data.model.json.EnterpriseRow
import com.example.kksl.data.model.json.KenyaBenchmarks
import com.example.kksl.data.model.json.SocialGivingQuartiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

enum class RentResolutionLevel {
    COUNTY_RESIDENCE,
    COUNTY_ALL,
    NATIONAL_RESIDENCE,
    NATIONAL_ALL
}

data class RentBenchmarkResult(
    val quartiles: BenchmarkQuartiles,
    val resolutionLevel: RentResolutionLevel,
    val county: String,
    val residence: String
)

class BenchmarkRepository(private val assetReader: AssetReader) {

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var cachedData: KenyaBenchmarks? = null

    suspend fun getBenchmarks(): KenyaBenchmarks {
        cachedData?.let { return it }
        return mutex.withLock {
            cachedData?.let { return@withLock it }
            val loaded = withContext(Dispatchers.IO) {
                try {
                    val text = assetReader.readAsset("data/kenya_benchmarks.json")
                    json.decodeFromString<KenyaBenchmarks>(text)
                } catch (e: Exception) {
                    println("Warning: Failed to load benchmarks asset: ${e.message}")
                    KenyaBenchmarks()
                }
            }
            cachedData = loaded
            loaded
        }
    }

    private fun scaleQuartiles(q: BenchmarkQuartiles): BenchmarkQuartiles {
        val uplift = BenchmarkConfig.cpiUplift
        return BenchmarkQuartiles(
            n = q.n,
            p25 = q.p25 * uplift,
            median = q.median * uplift,
            p75 = q.p75 * uplift
        )
    }

    private fun scaleSocialGivingQuartiles(q: SocialGivingQuartiles): SocialGivingQuartiles {
        val uplift = BenchmarkConfig.cpiUplift
        return SocialGivingQuartiles(
            n = q.n,
            p25 = q.p25 * uplift,
            median = q.median * uplift,
            p75 = q.p75 * uplift,
            medianMonthlyEquiv = q.medianMonthlyEquiv * uplift
        )
    }

    suspend fun getAllCounties(): List<String> {
        val benchmarks = getBenchmarks()
        val rentSection = benchmarks.rentMonthly ?: return emptyList()
        val countySet = LinkedHashSet<String>()
        rentSection.byCounty.forEach { countySet.add(it.county) }
        countySet.addAll(rentSection.countiesSuppressedNLt30)
        return countySet.toList()
    }

    suspend fun rentFor(county: String, residence: String): RentBenchmarkResult {
        val benchmarks = getBenchmarks()
        val rentSection = benchmarks.rentMonthly ?: return RentBenchmarkResult(
            quartiles = BenchmarkQuartiles(),
            resolutionLevel = RentResolutionLevel.NATIONAL_ALL,
            county = county,
            residence = residence
        )

        val targetRes = residence.lowercase().trim()

        // 1. County + residence
        val countyResMatch = rentSection.byCounty.firstOrNull {
            it.county.equals(county, ignoreCase = true) && it.residence.equals(targetRes, ignoreCase = true)
        }
        if (countyResMatch != null) {
            val q = BenchmarkQuartiles(countyResMatch.n, countyResMatch.p25, countyResMatch.median, countyResMatch.p75)
            return RentBenchmarkResult(scaleQuartiles(q), RentResolutionLevel.COUNTY_RESIDENCE, county, residence)
        }

        // 2. County(all)
        val countyAllMatch = rentSection.byCounty.firstOrNull {
            it.county.equals(county, ignoreCase = true) && it.residence.equals("all", ignoreCase = true)
        }
        if (countyAllMatch != null) {
            val q = BenchmarkQuartiles(countyAllMatch.n, countyAllMatch.p25, countyAllMatch.median, countyAllMatch.p75)
            return RentBenchmarkResult(scaleQuartiles(q), RentResolutionLevel.COUNTY_ALL, county, residence)
        }

        // 3. National residence
        if (targetRes == "urban") {
            return RentBenchmarkResult(scaleQuartiles(rentSection.urban), RentResolutionLevel.NATIONAL_RESIDENCE, county, residence)
        } else if (targetRes == "rural") {
            return RentBenchmarkResult(scaleQuartiles(rentSection.rural), RentResolutionLevel.NATIONAL_RESIDENCE, county, residence)
        }

        // 4. National
        return RentBenchmarkResult(scaleQuartiles(rentSection.national), RentResolutionLevel.NATIONAL_ALL, county, residence)
    }

    suspend fun getPayTv(residence: String): BenchmarkQuartiles {
        val benchmarks = getBenchmarks()
        val section = benchmarks.paytvMonthly ?: return BenchmarkQuartiles()
        val raw = when (residence.lowercase().trim()) {
            "urban" -> section.urban
            "rural" -> section.rural
            else -> section.national
        }
        return scaleQuartiles(raw)
    }

    suspend fun getSocialGiving(residence: String): SocialGivingQuartiles {
        val benchmarks = getBenchmarks()
        val section = benchmarks.socialGiving ?: return SocialGivingQuartiles()
        val raw = when (residence.lowercase().trim()) {
            "urban" -> section.annualKesUrban
            "rural" -> section.annualKesRural
            else -> section.annualKesAll
        }
        return scaleSocialGivingQuartiles(raw)
    }

    suspend fun getEnterpriseRows(): List<EnterpriseRow> {
        val benchmarks = getBenchmarks()
        val section = benchmarks.informalEnterpriseMonthlyProfit ?: return emptyList()
        val uplift = BenchmarkConfig.cpiUplift
        return section.rows.map { row ->
            row.copy(
                p25 = row.p25 * uplift,
                median = row.median * uplift,
                p75 = row.p75 * uplift
            )
        }
    }
}
