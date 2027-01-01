package com.alananasss.kittytune.core

/**
 * PurrWave identity constants.
 *
 * PurrWave is a fork of KittyTune Desktop (GPL-3.0) by alananasss:
 * the upstream project stays credited and linked, while the fork keeps its own
 * name, data directories and update channel.
 */
object Brand {
    const val NAME = "PurrWave"
    const val UPSTREAM_NAME = "KittyTune"
    const val UPSTREAM_AUTHOR = "alananasss"
    const val UPSTREAM_URL = "https://github.com/alan7383/KittyTuneDesktop"

    /** This fork's GitHub repository. Note: the account login is mpOO00 (letter O), display name mp0_0. */
    const val FORK_REPO = "mpOO00/PurrWave"
    const val FORK_URL = "https://github.com/$FORK_REPO"

    /**
     * GitHub "owner/repo" that publishes PurrWave's own releases.
     * In-app updates only ever look here, never at KittyTune's releases.
     */
    const val UPDATE_REPO = FORK_REPO

    val updatesEnabled: Boolean get() = UPDATE_REPO.isNotBlank()

    val releasesUrl: String
        get() = if (updatesEnabled) "https://github.com/$UPDATE_REPO/releases" else "$UPSTREAM_URL/releases"
}
