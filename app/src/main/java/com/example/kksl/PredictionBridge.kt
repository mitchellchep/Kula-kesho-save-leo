package com.example.kksl

import com.chaquo.python.Python
import org.json.JSONObject

data class CategoryResult(
    val note: String,
    val category: String,
    val confidence: Double?
)

data class OverspendResult(
    val overspendRisk: Boolean,
    val probability: Double?
)

object PredictionBridge {

    private fun getModule() = Python.getInstance().getModule("app")

    fun classifyNote(note: String): CategoryResult {
        val rawJson = getModule().callAttr("classify_note", note).toString()
        val json = JSONObject(rawJson)
        return CategoryResult(
            note = json.optString("note", note),
            category = json.optString("category", "Other"),
            confidence = if (json.has("confidence")) json.getDouble("confidence") else null
        )
    }

    fun predictOverspend(
        age: Double = 21.0,
        monthlyIncome: Double,
        financialAid: Double = 0.0,
        tuition: Double = 0.0,
        gender: String = "",
        yearInSchool: String = "Junior",
        major: String = "",
        preferredPaymentMethod: String = "M-Pesa"
    ): OverspendResult {
        val rawJson = getModule().callAttr(
            "predict_overspend",
            age,
            monthlyIncome,
            financialAid,
            tuition,
            gender,
            yearInSchool,
            major,
            preferredPaymentMethod
        ).toString()

        val json = JSONObject(rawJson)
        return OverspendResult(
            overspendRisk = json.optBoolean("overspend_risk", false),
            probability = if (json.has("probability")) json.getDouble("probability") else null
        )
    }
}