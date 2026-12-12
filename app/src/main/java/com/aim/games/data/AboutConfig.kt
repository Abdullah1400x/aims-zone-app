package com.aim.games.data

import androidx.annotation.DrawableRes
import com.aim.games.R

/**
 * Editable configuration for the About AIMS ZONE & Developer Profile card.
 * Update any field here before release — UI layouts automatically reflect changes.
 *
 * To replace the generic avatar with your own image:
 * 1. Copy your square image (PNG/JPG/WebP) to app/src/main/res/drawable/dev_avatar.png
 * 2. Change developerAvatarRes below from R.drawable.dev_avatar_placeholder to R.drawable.dev_avatar
 */
object AboutConfig {
    const val developerName: String = "Abdullah Ibn Masud"
    const val developerRole: String = "Founder & Developer — AIM's ZONE"

    @DrawableRes
    val developerAvatarRes: Int = R.drawable.dev_avatar_placeholder

    const val aboutTitle: String = "About AIM's ZONE"
    const val aboutDescriptionPrimary: String =
        "AIM's ZONE is a gaming platform built to bring people together through fun, friendly competition, and engaging gameplay."
    const val aboutDescriptionSecondary: String =
        "From classic board games to exciting multiplayer experiences, AIM's ZONE aims to create a place where players can enjoy games, challenge friends, and make every match memorable."
    const val aboutTagline: String = "Built with passion. Designed for players."

    const val officialWebsiteUrl: String = "https://aimszone.web.app"
    const val officialWebsiteDisplay: String = "aimszone.web.app"

    const val creditsText: String = "Platform Engineering · Android & Web Multiplayer Suite"
    const val copyrightText: String = "© 2026 AIM's ZONE · Abdullah Ibn Masud"

    /** Optional display override; leaves null to read versionName from AndroidManifest/Gradle. */
    val appVersionOverride: String? = null
}
