package com.example.template.network.utils

import io.github.jan.supabase.annotations.SupabaseExperimental
import io.github.jan.supabase.auth.UrlLauncher

@OptIn(SupabaseExperimental::class)
expect val urlLauncherAdapted : UrlLauncher