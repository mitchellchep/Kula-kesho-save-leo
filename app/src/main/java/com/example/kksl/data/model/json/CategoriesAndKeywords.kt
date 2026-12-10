package com.example.kksl.data.model.json

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CategoriesAndKeywords(
    @SerialName("_meta") val meta: CategoriesMeta? = null,
    val categories: List<CategoryItem> = emptyList()
)

@Serializable
data class CategoriesMeta(
    val matching: String? = null,
    val provenance: String? = null,
    val warning: String? = null
)

@Serializable
data class CategoryItem(
    val id: String,
    val name: String,
    val kind: String, // income | expense | internal
    val origin: String? = null,
    @SerialName("source_categories") val sourceCategories: List<SourceCategory> = emptyList(),
    @SerialName("keywords_data") val keywordsData: List<String> = emptyList(),
    @SerialName("keywords_manual") val keywordsManual: List<String> = emptyList(),
    val note: String? = null
)

@Serializable
data class SourceCategory(
    val dataset: String? = null,
    val category: String? = null
)
