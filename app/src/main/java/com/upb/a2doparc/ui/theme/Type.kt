package com.upb.a2doparc.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Estilos por defecto de Material 3; se copian y se agrandan abajo. */
private val Base = Typography()

/**
 * Tipografía legible: textos de lectura más grandes que los de Material por defecto
 * (cuerpo de 18 sp) y títulos en negrita.
 */
val Typography = Typography(
    bodyLarge = Base.bodyLarge.copy(fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = Base.bodyMedium.copy(fontSize = 16.sp, lineHeight = 24.sp),
    titleLarge = Base.titleLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = Base.titleMedium.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    labelLarge = Base.labelLarge.copy(fontSize = 16.sp),
    labelMedium = Base.labelMedium.copy(fontSize = 14.sp)
)
