plugins {
    id("booktracker.kmp-compose")
}

// Features use the icons, so the generated Res class is public here
compose.resources {
    publicResClass = true
}
