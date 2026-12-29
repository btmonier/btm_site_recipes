package org.btmonier.recipes.model

import kotlinx.serialization.Serializable

@Serializable
data class SiteConfig(
    val name: String,
    val title: String,
    val subtitle: String? = null,
    val description: String? = null,
    /** Display settings for recipe categories, keyed by folder name in `recipes_md`. */
    val categories: Map<String, CategoryConfig> = emptyMap()
)

@Serializable
data class CategoryConfig(
    /** Display name. Defaults to the folder name in title case. */
    val name: String? = null,
    /** Material Icons ligature, e.g. "cake". */
    val icon: String? = null
)

