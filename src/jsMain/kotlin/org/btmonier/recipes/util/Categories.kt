package org.btmonier.recipes.util

import org.btmonier.recipes.model.Recipe
import org.btmonier.recipes.model.SiteConfig

private const val DEFAULT_ICON = "restaurant_menu"

/** A recipe category, ready for display. */
data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val count: Int
) {
    val href: String get() = "#category-$id"
}

/**
 * Collects the categories used by [recipes], sorted by name. Names and icons come from
 * [config]; a category that isn't listed there gets a title-cased name and a generic icon.
 */
fun buildCategories(recipes: List<Recipe>, config: SiteConfig): List<Category> =
    recipes.mapNotNull { it.metadata.category }
        .groupingBy { it }
        .eachCount()
        .map { (id, count) ->
            val settings = config.categories[id]
            Category(
                id = id,
                name = settings?.name ?: titleCase(id),
                icon = settings?.icon ?: DEFAULT_ICON,
                count = count
            )
        }
        .sortedBy { it.name.lowercase() }

fun recipeCountLabel(count: Int): String = if (count == 1) "1 recipe" else "$count recipes"

private fun titleCase(id: String): String =
    id.split('_', '-').joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
