// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Google Services Plug-In
    id("com.google.gms.google-services") version "4.6.0" apply false
    // KSP for Room
    alias(libs.plugins.ksp) apply false
}