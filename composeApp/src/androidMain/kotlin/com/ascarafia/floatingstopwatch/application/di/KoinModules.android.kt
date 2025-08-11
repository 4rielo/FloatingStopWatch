package com.ascarafia.floatingstopwatch.application.di

import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarter
import com.ascarafia.floatingstopwatch.application.service.PlatformServiceStarterAndroid
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.bind

actual val platformModule: Module
    get() = module {
        single { PlatformServiceStarterAndroid(androidApplication()) }.bind<PlatformServiceStarter>()
    }