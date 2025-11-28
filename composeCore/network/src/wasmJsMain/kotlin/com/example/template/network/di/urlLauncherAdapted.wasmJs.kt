package com.example.template.network.di

import io.github.jan.supabase.auth.UrlLauncher

@OptIn(markerClass = [io.github.jan.supabase.annotations.SupabaseExperimental::class])
actual val urlLauncherAdapted: io.github.jan.supabase.auth.UrlLauncher
    get() = UrlLauncher.DEFAULT