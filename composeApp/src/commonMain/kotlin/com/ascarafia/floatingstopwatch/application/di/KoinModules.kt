package com.ascarafia.floatingstopwatch.application.di

import com.ascarafia.floatingstopwatch.ui.presentation.main_screen.MainViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModules: List<Module> get() = sharedModules + platformModule

expect val platformModule: Module

val sharedModules: List<Module> get() = listOf( viewModelsModule )

val viewModelsModule = module {
    viewModelOf(::MainViewModel)
}
