package com.nocomment.engine

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FeatureRule(
    val id: String,
    val name: String,
    val defaultEnabled: Boolean = true,
    val detector: String,
)

@Serializable
data class AppBlockRules(
    val id: String,
    val name: String,
    @SerialName("package") val packageName: String,
    val packages: List<String> = emptyList(),
    val features: List<FeatureRule>,
) {
    fun allPackageNames(): List<String> =
        (listOf(packageName) + packages).filter { it.isNotBlank() }.distinct()
}

data class ActiveFeature(
    val packageName: String,
    val feature: FeatureRule,
)
