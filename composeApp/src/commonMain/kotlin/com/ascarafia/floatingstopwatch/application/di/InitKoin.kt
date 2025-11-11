package com.ascarafia.floatingstopwatch.application.di

import com.ascarafia.floatingstopwatch.ui.presentation.live_activity.LiveActivityManager
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(config: KoinAppDeclaration? = null, liveActivityManager: LiveActivityManager? = null) {
    startKoin {
        liveActivityManager?.let {
            val iosSpecific = module { single { liveActivityManager } }
            modules(iosSpecific)
        }
        config?.invoke(this)
        modules(appModules)
    }
}