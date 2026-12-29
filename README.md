# Recipes

Basic recipe website built using [Kotlin Multiplatform](https://kotlinlang.org/docs/multiplatform.html)

- **Static website and interface**: Kotlin/JS and `kotlinx-html`
- **Markdown recipe parser to JSON**: Kotlin/JVM and `kotlinx-serialization`

## Prerequisites

- JDK 21+

## Actions

Build the project:
```bash
./gradlew build
```

Convert markdown recipes to JSON:
```bash
./gradlew convertRecipesToJson
```

### Categories

A recipe's category is the folder it's in under `recipes_md` (e.g. `recipes_md/cakes/`). To add a category, add a folder.
Its display name and [icon](https://fonts.google.com/icons?icon.set=Material+Icons) can be set under `categories` in
`src/jsMain/resources/content/site.json`; otherwise the folder name and a generic icon are used.

Run the development server locally:
```bash
./gradlew jsBrowserDevelopmentRun
```
