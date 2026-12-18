// AGP 9.5.0 includes built-in Kotlin support.
// Do NOT apply org.jetbrains.kotlin.android here or in :app.
plugins {
    id("com.android.application") version "9.5.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.10" apply false
}
