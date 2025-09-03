package com.example.bdiatlas.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush

// Dégradé vertical tricolore (vert → blanc → rouge)
val burundiGradient: Brush
    get() = Brush.linearGradient(
        colors = listOf(BurundiGreen, BurundiWhite, BurundiRed),
        start = Offset(0f, 0f),
        end   = Offset(0f, 1000f)
    )
