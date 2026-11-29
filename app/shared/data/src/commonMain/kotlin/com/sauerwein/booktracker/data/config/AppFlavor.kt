package com.sauerwein.booktracker.data.config

/**
 * Which app is installed. The dev and the prod app can be installed side by side, so each has its
 * own login redirect scheme, also when the dev app switches to the prod backend.
 *
 * `initKoin` declares it; it is no Koin definition. Mark each parameter `@Provided`: on the class,
 * other Gradle modules do not see the annotation.
 */
enum class AppFlavor(
    val id: String,
    val defaultEnvironment: AppEnvironment,
    private val redirectScheme: String,
) {
    DEV(id = "dev", defaultEnvironment = AppEnvironment.DEV, redirectScheme = "booktracker-dev"),
    PROD(id = "prod", defaultEnvironment = AppEnvironment.PROD, redirectScheme = "booktracker"),
    ;

    val authRedirectUri: String get() = "$redirectScheme://auth/callback"
    val postLogoutRedirectUri: String get() = "$redirectScheme://auth/logout"

    companion object {
        fun fromId(id: String): AppFlavor =
            entries.firstOrNull { it.id == id }
                ?: throw IllegalArgumentException("Unknown app flavor '$id', expected one of ${entries.map { it.id }}")
    }
}
