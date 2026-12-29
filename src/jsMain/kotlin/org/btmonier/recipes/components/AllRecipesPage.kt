package org.btmonier.recipes.components

import kotlinx.html.*
import kotlinx.html.dom.create
import kotlinx.browser.document
import org.btmonier.recipes.model.Recipe
import org.btmonier.recipes.util.Category
import org.btmonier.recipes.util.recipeCountLabel
import org.w3c.dom.HTMLElement

/**
 * Lists every recipe, or only those in [selected] when a category is chosen.
 */
fun createAllRecipesPage(
    allRecipes: List<Recipe>,
    categories: List<Category>,
    selected: Category? = null
): HTMLElement {
    val recipes = if (selected == null) allRecipes else allRecipes.filter { it.metadata.category == selected.id }
    
    return document.create.div("all-recipes-container") {
        div("all-recipes-header") {
            h1("all-recipes-title") { +(selected?.name ?: "All Recipes") }
            p("all-recipes-count") { +recipeCountLabel(recipes.size) }
        }
        
        if (categories.isNotEmpty()) {
            nav("category-filter") {
                attributes["aria-label"] = "Recipe categories"
                categoryChip("#all-recipes", "All", allRecipes.size, selected == null)
                categories.forEach { category ->
                    categoryChip(category.href, category.name, category.count, category == selected)
                }
            }
        }
        
        div("all-recipes-grid") {
            id = "all-recipes-grid"
            recipes.forEach { recipe ->
                a(href = "#recipe-${recipe.metadata.slug}", classes = "recipe-card md-card md-card-elevated") {
                    attributes["data-slug"] = recipe.metadata.slug
                    
                    div("recipe-card-header") {
                        h2("recipe-card-title") { +recipe.metadata.title }
                        if (recipe.metadata.tags.isNotEmpty()) {
                            div("recipe-card-tags") {
                                recipe.metadata.tags.take(3).forEach { tag ->
                                    span("recipe-card-tag") { +tag }
                                }
                            }
                        }
                    }
                    
                    if (recipe.metadata.prepTime != null || recipe.metadata.cookTime != null) {
                        div("recipe-card-metadata") {
                            recipe.metadata.prepTime?.let {
                                span("recipe-card-time") {
                                    span("material-icons") { +"schedule" }
                                    +it
                                }
                            }
                            recipe.metadata.cookTime?.let {
                                span("recipe-card-time") {
                                    span("material-icons") { +"timer" }
                                    +it
                                }
                            }
                        }
                    }
                    
                    span("material-icons recipe-card-arrow") { +"arrow_forward" }
                }
            }
        }
    }
}

private fun FlowContent.categoryChip(href: String, name: String, count: Int, isSelected: Boolean) {
    a(href = href, classes = if (isSelected) "category-chip selected" else "category-chip") {
        if (isSelected) attributes["aria-current"] = "page"
        +name
        span("category-chip-count") { +count.toString() }
    }
}
