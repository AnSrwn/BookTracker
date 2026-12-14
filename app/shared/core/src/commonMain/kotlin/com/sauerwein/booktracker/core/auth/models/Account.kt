package com.sauerwein.booktracker.core.auth.models

/** The signed-in user as Keycloak's ID token describes them. First and last name are optional there. */
data class Account(
    val name: String?,
    val email: String,
) {
    /** "Jamie Reader" → "JR". Without a name, the first letter of the email. */
    val initials: String
        get() {
            val words = name?.split(' ')?.filter { it.isNotBlank() }.orEmpty()
            val letters =
                when {
                    words.size >= 2 -> "${words.first().first()}${words.last().first()}"
                    words.size == 1 -> words.first().first().toString()
                    else -> email.firstOrNull()?.toString().orEmpty()
                }
            return letters.uppercase()
        }
}
