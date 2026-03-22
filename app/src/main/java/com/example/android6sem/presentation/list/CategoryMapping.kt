package com.example.android6sem.presentation.list

object CategoryMapping {
    private val categoryToCode = mapOf(
        "physics" to "phy",
        "chemistry" to "che",
        "literature" to "lit",
        "peace" to "pea",
        "medicine" to "med",
        "economics" to "eco"
    )

    private val codeToCategory = mapOf(
        "phy" to "physics",
        "che" to "chemistry",
        "lit" to "literature",
        "pea" to "peace",
        "med" to "medicine",
        "eco" to "economics"
    )

    fun getCode(displayName: String): String? = categoryToCode[displayName.lowercase()]

    fun getDisplayName(code: String): String? = codeToCategory[code]

    fun getDisplayCategories(): List<String> = categoryToCode.keys.toList()
}