package com.alananasss.kittytune.core

/**
 * Reads a PurrWave environment variable by suffix, e.g. `DEMUCS` reads `PURRWAVE_DEMUCS`.
 *
 * The old `KITTYTUNE_*` names stay as a fallback so existing scripts and setups keep working after the
 * fork's rename (ROADMAP item 6).
 */
fun purrwaveEnv(suffix: String): String? =
    System.getenv("PURRWAVE_$suffix") ?: System.getenv("KITTYTUNE_$suffix")
