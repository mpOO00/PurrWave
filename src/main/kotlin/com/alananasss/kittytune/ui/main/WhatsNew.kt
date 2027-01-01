package com.alananasss.kittytune.ui.main

import com.alananasss.kittytune.BuildConfig
import com.alananasss.kittytune.core.Prefs

/**
 * "What's new" card shown once for each card revision.
 *
 * [checkAtStartup] is called once from `main()` (not from composables), so screens rendered in
 * tests never see the dialog. The card only appears for people who already ran PurrWave before:
 * a fresh install gets the welcome flow instead. [CARD_ID] is bumped whenever the card's contents
 * change; the stored value is what the user has already dismissed.
 */
object WhatsNew {
    /** Bump when the card's list of changes changes. */
    const val CARD_ID = "3.0.0+2"

    const val SEEN_CARD_KEY = "whats_new_seen_card"
    private const val LAST_RUN_KEY = "whats_new_last_run"

    @Volatile
    var pending: Boolean = false
        private set

    /** Pure decision, so the rule can be pinned by a test. */
    fun shouldShow(seenCard: String?, hasPriorRun: Boolean, cardId: String): Boolean =
        hasPriorRun && cardId.isNotBlank() && seenCard != cardId

    fun checkAtStartup() {
        val seen = Prefs.getString(SEEN_CARD_KEY, null)
        val hasPriorRun = Prefs.getString(LAST_RUN_KEY, null) != null
        pending = shouldShow(seen, hasPriorRun, CARD_ID)
        Prefs.putString(LAST_RUN_KEY, BuildConfig.VERSION_NAME)
    }

    fun markShown() {
        pending = false
        Prefs.putString(SEEN_CARD_KEY, CARD_ID)
    }
}
