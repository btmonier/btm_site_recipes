package org.btmonier.recipes.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RecipeMetadata(
    val title: String,
    val slug: String,
    val date: String? = null,
    val tags: List<String> = emptyList(),
    val servings: Int? = null,
    @SerialName("prep_time")
    val prepTime: String? = null,
    @SerialName("cook_time")
    val cookTime: String? = null,
    @SerialName("latent_time")
    val latentTime: String? = null,
    /** Free-text yield (e.g. "2 loaves"), for amounts that aren't a plain number of servings. */
    @SerialName("yield")
    val recipeYield: String? = null,
    /** Where the recipe came from. Supports inline markdown, e.g. a link. */
    val source: String? = null,
    /** Id of the category, taken from the recipe's folder in `recipes_md` (e.g. "muffins_scones"). */
    val category: String? = null
)

