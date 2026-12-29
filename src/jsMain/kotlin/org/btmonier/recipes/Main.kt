package org.btmonier.recipes

import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.html.*
import kotlinx.html.dom.append
import kotlinx.html.dom.create
import org.btmonier.recipes.components.*
import org.btmonier.recipes.model.*
import org.btmonier.recipes.util.Category
import org.btmonier.recipes.util.buildCategories
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement

private val scope = MainScope()

private var currentPage = "recipes"
private var siteConfig: SiteConfig? = null
private var recipesData: List<Recipe>? = null
private var currentRecipe: Recipe? = null
private var currentCategory: Category? = null
private var categories: List<Category> = emptyList()

fun main() {
    console.log("Recipe app: main() called")
    // Use DOMContentLoaded for faster initialization
    // This fires when the DOM is ready, before images/stylesheets finish loading
    val readyState = document.readyState.asDynamic().toString() as String
    console.log("Recipe app: document.readyState = $readyState")
    if (readyState == "complete" || readyState == "interactive") {
        // DOM is already ready, initialize immediately
        console.log("Recipe app: DOM already ready, initializing immediately")
        initializeApp()
    } else {
        // Wait for DOM to be ready
        console.log("Recipe app: Waiting for DOMContentLoaded")
        document.addEventListener("DOMContentLoaded", {
            console.log("Recipe app: DOMContentLoaded fired, initializing")
            initializeApp()
        })
    }
}

private fun initializeApp() {
    console.log("Recipe app: initializeApp() called")
    showLoading()
    
    scope.launch {
        try {
            console.log("Recipe app: Loading site config...")
            // Load all content
            siteConfig = ContentLoader.loadSiteConfig()
            console.log("Recipe app: Site config loaded: ${siteConfig?.name}")
            
            console.log("Recipe app: Loading recipes...")
            recipesData = ContentLoader.loadRecipes()
            console.log("Recipe app: Loaded ${recipesData?.size ?: 0} recipes")
            
            categories = buildCategories(recipesData!!, siteConfig!!)
            
            // Get initial page from hash
            resolveRoute()
            
            // Render the application
            renderApp()
            
            // Links are plain "#..." anchors, so this handles both clicks and back/forward
            window.onhashchange = {
                resolveRoute()
                renderPage()
                updateActiveNavItems()
                window.scrollTo(0.0, 0.0)
            }
            
        } catch (e: Exception) {
            showError("Failed to load content: ${e.message}")
            console.error("Error loading content:", e)
        }
    }
}

/**
 * Sets the current page from the URL hash. Unknown recipes, categories and pages
 * fall back to the front page.
 */
private fun resolveRoute() {
    val hash = window.location.hash.removePrefix("#")
    currentRecipe = null
    currentCategory = null
    currentPage = "recipes"
    
    when {
        hash.startsWith("recipe-") -> {
            val slug = hash.removePrefix("recipe-")
            currentRecipe = recipesData?.find { it.metadata.slug == slug }
            if (currentRecipe != null) currentPage = "recipe"
        }
        hash.startsWith("category-") -> {
            val id = hash.removePrefix("category-")
            currentCategory = categories.find { it.id == id }
            if (currentCategory != null) currentPage = "all-recipes"
        }
        hash == "all-recipes" -> currentPage = "all-recipes"
    }
}

private fun showLoading() {
    document.body?.innerHTML = ""
    document.body?.append {
        div("loading") {
            div("loading-spinner") {}
            p("loading-text") { +"Loading..." }
        }
    }
}

private fun showError(message: String) {
    document.body?.innerHTML = ""
    document.body?.append {
        div {
            id = "error-container"
            style = """
                display: flex;
                flex-direction: column;
                align-items: center;
                justify-content: center;
                min-height: 100vh;
                padding: 24px;
                text-align: center;
            """.trimIndent()
            span("material-icons") {
                style = "font-size: 64px; color: var(--md-sys-color-error); margin-bottom: 16px;"
                +"error_outline"
            }
            h2 { 
                style = "margin-bottom: 8px;"
                +"Something went wrong" 
            }
            p { 
                style = "color: var(--md-sys-color-on-surface-variant);"
                +message 
            }
            button(classes = "md-button md-button-filled") {
                id = "retry-button"
                style = "margin-top: 24px;"
                +"Retry"
            }
        }
    }
    
    document.getElementById("retry-button")?.addEventListener("click", {
        window.location.reload()
    })
}

private fun renderApp() {
    document.body?.innerHTML = ""
    document.title = "${getPageTitle(currentPage)} - ${siteConfig?.name ?: "Recipes"}"
    
    val appLayout = document.create.div("app-layout") {
        id = "app-layout"
    }
    document.body?.appendChild(appLayout)
    
    // Create Navigation Bar
    appLayout.appendChild(createNavBar())
    
    // Create Main Content Area
    val mainContent = document.create.div("main-content") {
        id = "main-content"
    }
    appLayout.appendChild(mainContent)
    
    // Create Page Container
    val pageContainer = document.create.div("page-container") {
        id = "page-container"
    }
    mainContent.appendChild(pageContainer)
    
    // Create Footer
    appLayout.appendChild(createFooter())
    
    // Render current page
    renderPage()
    updateActiveNavItems()
    
    // Setup logo click handler
    setupNavigation()
}

private fun createNavBar(): HTMLElement {
    val config = siteConfig!!
    
    return document.create.nav("nav-bar") {
        id = "nav-bar"
        
        // Brand/Logo
        div("nav-bar-brand") {
            div("nav-bar-logo") {
                id = "nav-logo"
                title = config.name
                img(classes = "nav-logo-img", src = "images/avatar.svg", alt = config.name)
            }
            div("nav-bar-title-group") {
                span("nav-bar-title") { +"Brandon Monier" }
                span("nav-bar-subtitle") { +"(recipes)" }
            }
        }
        
        // Navigation Items
        div("nav-bar-items") {
            a(href = "#all-recipes", classes = "nav-bar-item") {
                attributes["data-page"] = "all-recipes"
                span("material-icons") { +"menu_book" }
                span("nav-bar-item-label") { +"All Recipes" }
            }
        }
    }
}

private fun createFooter(): HTMLElement {
    return document.create.footer("site-footer") {
        id = "site-footer"
        
        div("footer-content") {
            // Left side - avatar and copyright
            div("footer-left") {
                img(src = "images/avatar.svg", alt = "Brandon Monier", classes = "footer-avatar") {}
                span("footer-copyright") {
                    +"© ${kotlin.js.Date().getFullYear()} Brandon Monier"
                }
            }
            
            // Right side - version and GitHub link
            div("footer-right") {
                span("footer-version") {
                    +"v${BuildConfig.VERSION}"
                }
                a(href = "https://github.com/btmonier/btm_site_recipes", target = "_blank", classes = "footer-github") {
                    title = "View source on GitHub"
                    i("fa-brands fa-github") {}
                }
            }
        }
    }
}

private fun renderPage() {
    val container = document.getElementById("page-container") ?: return
    container.innerHTML = ""
    
    // Update document title
    val pageTitle = when (currentPage) {
        "recipe" -> currentRecipe?.metadata?.title ?: "Recipe"
        "all-recipes" -> currentCategory?.name ?: getPageTitle(currentPage)
        else -> getPageTitle(currentPage)
    }
    document.title = "$pageTitle - ${siteConfig?.name ?: "Recipes"}"
    
    val pageContent: HTMLElement = when (currentPage) {
        "recipes" -> createRecipeListPage(siteConfig!!, recipesData!!, categories)
        "all-recipes" -> createAllRecipesPage(recipesData!!, categories, currentCategory)
        "recipe" -> {
            val recipe = currentRecipe ?: recipesData!!.first()
            createRecipePage(recipe, categories.find { it.id == recipe.metadata.category })
        }
        else -> createRecipeListPage(siteConfig!!, recipesData!!, categories)
    }
    
    container.appendChild(pageContent)
    scrollToSelectedCategory(container)
}

/**
 * Centers the selected category chip, since on small screens the chips are one scrollable row
 */
private fun scrollToSelectedCategory(container: Element) {
    val filter = container.querySelector(".category-filter") as? HTMLElement ?: return
    val chip = filter.querySelector(".category-chip.selected") as? HTMLElement ?: return
    filter.scrollLeft = chip.offsetLeft - (filter.clientWidth - chip.offsetWidth) / 2.0
}

private fun setupNavigation() {
    // Logo click navigates to front page (no hash)
    document.getElementById("nav-logo")?.addEventListener("click", {
        window.history.pushState(null, "", window.location.pathname)
        resolveRoute()
        renderPage()
        updateActiveNavItems()
        window.scrollTo(0.0, 0.0)
    })
}

private fun updateActiveNavItems() {
    document.querySelectorAll(".nav-bar-item").asList().forEach { element ->
        val page = element.getAttribute("data-page")
        if (page == currentPage || (currentPage == "recipe" && page == "all-recipes")) {
            element.classList.add("active")
        } else {
            element.classList.remove("active")
        }
    }
}

private fun getPageTitle(page: String): String {
    return when (page) {
        "recipes" -> "Recipe Search"
        "all-recipes" -> "All Recipes"
        "recipe" -> "Recipe"
        else -> "Recipe Search"
    }
}

// Extension function to convert NodeList to List
private fun org.w3c.dom.NodeList.asList(): List<Element> {
    val list = mutableListOf<Element>()
    for (i in 0 until this.length) {
        this.item(i)?.let { list.add(it as Element) }
    }
    return list
}

