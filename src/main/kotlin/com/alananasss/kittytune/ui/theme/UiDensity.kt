package com.alananasss.kittytune.ui.theme

import androidx.compose.runtime.compositionLocalOf
import com.alananasss.kittytune.data.local.UiDensity

/** The current interface density, provided once at the root so settings rows and panels share it. */
val LocalUiDensity = compositionLocalOf { UiDensity.COMFORTABLE }
