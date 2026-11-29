package com.sauerwein.booktracker.ui.common.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module

/** Root Koin module of shared/ui/common (D45, D46), e.g. for [com.sauerwein.booktracker.ui.common.SnackbarController]. */
@Module
@Configuration
@ComponentScan("com.sauerwein.booktracker.ui.common")
class CommonModule
