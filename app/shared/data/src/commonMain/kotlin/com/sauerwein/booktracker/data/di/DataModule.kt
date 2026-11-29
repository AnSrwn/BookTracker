package com.sauerwein.booktracker.data.di

import com.sauerwein.booktracker.data.config.AppEnvironment
import com.sauerwein.booktracker.data.config.AppFlavor
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Provided
import org.koin.core.annotation.Singleton

@Module
@Configuration
@ComponentScan("com.sauerwein.booktracker.data")
class DataModule {
    @Singleton
    fun environment(
        @Provided flavor: AppFlavor,
    ): AppEnvironment = flavor.defaultEnvironment
}
