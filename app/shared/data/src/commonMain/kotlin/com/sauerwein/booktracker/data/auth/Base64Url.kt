package com.sauerwein.booktracker.data.auth

import kotlin.io.encoding.Base64

/** Base64url without padding, as PKCE (RFC 7636) and JWTs use it. */
internal val Base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
