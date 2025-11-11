package com.ascarafia.floatingstopwatch.application.di

import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarter
import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarterIos
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule: Module
    get() = module {
        single { PlatformServiceStarterIos(get() ) }.bind<PlatformServiceStarter>()
    }