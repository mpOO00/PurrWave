package com.alananasss.kittytune.ui.player

/**
 * PurrWave's built-in effect presets.
 *
 * They seed the saved-preset shelf on a fresh profile and then behave like presets the user saved:
 * they can be applied, edited, renamed or deleted. Deleted built-ins stay deleted, because a stored
 * map that is not empty is never re-seeded.
 */
object BuiltInAudioFxPresets {
    private val signatureEq = listOf(5.0f, 4.5f, 3.5f, 2.0f, 0.5f, -1.0f, -2.0f, -1.0f, 0.0f, 1.0f, 2.0f, 3.0f, 3.5f, 4.0f, 4.5f, 4.0f)
    private val nightEq = listOf(4.5f, 4.0f, 2.5f, 1.0f, -0.5f, -1.5f, -1.5f, -1.0f, -0.5f, 0.0f, 0.5f, 1.0f, 1.5f, 1.5f, 1.0f, 0.5f)
    private val clubEq = listOf(5.5f, 5.0f, 4.0f, 2.5f, 1.0f, -0.5f, -1.5f, -1.0f, 0.0f, 1.5f, 2.5f, 3.5f, 4.5f, 5.0f, 5.0f, 4.5f)

    fun all(): Map<String, AudioFxPreset> = linkedMapOf(
        "PurrWave Lo-Fi" to AudioFxPreset(
            effects = AudioEffectsState(
                isVinylLoFiEnabled = true,
                vinylCrackles = 0.45f,
                vinylFlutter = 0.35f,
                isBassBoostEnabled = true,
                bassBoostIntensity = 0.35f,
            ),
            equalizer = EqualizerState(
                isEnabled = true,
                preampDb = -1.5f,
                bandGainsDb = nightEq,
                selectedPreset = "PurrWave Night",
            ),
        ),
        "PurrWave 8D Night" to AudioFxPreset(
            effects = AudioEffectsState(
                is8DEnabled = true,
                eightDSpeed = 0.35f,
                isNightDriveEnabled = true,
                isReverbEnabled = true,
                reverbIntensity = 0.35f,
            ),
            equalizer = EqualizerState(
                isEnabled = true,
                preampDb = -2.0f,
                bandGainsDb = nightEq,
                selectedPreset = "PurrWave Night",
            ),
        ),
        "PurrWave Slowed" to AudioFxPreset(
            effects = AudioEffectsState(
                speed = 0.85f,
                isPitchEnabled = true,
                isReverbEnabled = true,
                reverbIntensity = 0.6f,
                isBassBoostEnabled = true,
                bassBoostIntensity = 0.4f,
            ),
            equalizer = EqualizerState(
                isEnabled = true,
                preampDb = -1.5f,
                bandGainsDb = signatureEq,
                selectedPreset = "PurrWave",
            ),
        ),
        "PurrWave Club" to AudioFxPreset(
            effects = AudioEffectsState(
                isBassBoostEnabled = true,
                bassBoostIntensity = 0.55f,
                isSuperWideEnabled = true,
                superWideWidth = 0.6f,
                superWideDepth = 0.4f,
            ),
            equalizer = EqualizerState(
                isEnabled = true,
                preampDb = -2.0f,
                bandGainsDb = clubEq,
                selectedPreset = "PurrWave Club",
            ),
        ),
    )
}
