package com.example.kksl.data.model.json

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KenyaBenchmarks(
    @SerialName("_meta") val meta: BenchmarkMeta? = null,
    @SerialName("rent_monthly") val rentMonthly: RentMonthlySection? = null,
    @SerialName("paytv_monthly") val paytvMonthly: PayTvSection? = null,
    @SerialName("social_giving") val socialGiving: SocialGivingSection? = null,
    @SerialName("informal_enterprise_monthly_profit") val informalEnterpriseMonthlyProfit: EnterpriseSection? = null
)

@Serializable
data class BenchmarkMeta(
    val app: String? = null,
    val generated: String? = null,
    val currency: String? = null,
    @SerialName("data_vintage") val dataVintage: String? = null,
    val source: String? = null,
    @SerialName("licence_note") val licenceNote: String? = null,
    val method: String? = null,
    val caveats: List<String> = emptyList()
)

@Serializable
data class BenchmarkQuartiles(
    val n: Int = 0,
    val p25: Double = 0.0,
    val median: Double = 0.0,
    val p75: Double = 0.0
)

@Serializable
data class SocialGivingQuartiles(
    val n: Int = 0,
    val p25: Double = 0.0,
    val median: Double = 0.0,
    val p75: Double = 0.0,
    @SerialName("median_monthly_equiv") val medianMonthlyEquiv: Double = 0.0
)

@Serializable
data class CountyRent(
    val county: String,
    val residence: String, // all | urban | rural
    val n: Int = 0,
    val p25: Double = 0.0,
    val median: Double = 0.0,
    val p75: Double = 0.0
)

@Serializable
data class RentMonthlySection(
    val definition: String? = null,
    val national: BenchmarkQuartiles = BenchmarkQuartiles(),
    val urban: BenchmarkQuartiles = BenchmarkQuartiles(),
    val rural: BenchmarkQuartiles = BenchmarkQuartiles(),
    @SerialName("by_county") val byCounty: List<CountyRent> = emptyList(),
    @SerialName("counties_suppressed_n_lt_30") val countiesSuppressedNLt30: List<String> = emptyList()
)

@Serializable
data class PayTvSection(
    val definition: String? = null,
    val national: BenchmarkQuartiles = BenchmarkQuartiles(),
    val urban: BenchmarkQuartiles = BenchmarkQuartiles(),
    val rural: BenchmarkQuartiles = BenchmarkQuartiles()
)

@Serializable
data class SocialGivingSection(
    val definition: String? = null,
    @SerialName("share_of_households_giving_weighted") val shareOfHouseholdsGivingWeighted: Double = 0.0,
    @SerialName("annual_kes_all") val annualKesAll: SocialGivingQuartiles = SocialGivingQuartiles(),
    @SerialName("annual_kes_urban") val annualKesUrban: SocialGivingQuartiles = SocialGivingQuartiles(),
    @SerialName("annual_kes_rural") val annualKesRural: SocialGivingQuartiles = SocialGivingQuartiles()
)

@Serializable
data class EnterpriseRow(
    val trade: String,
    val n: Int = 0,
    val p25: Double = 0.0,
    val median: Double = 0.0,
    val p75: Double = 0.0,
    @SerialName("share_with_loss") val shareWithLoss: Double = 0.0
)

@Serializable
data class EnterpriseSection(
    val definition: String? = null,
    val rows: List<EnterpriseRow> = emptyList()
)
