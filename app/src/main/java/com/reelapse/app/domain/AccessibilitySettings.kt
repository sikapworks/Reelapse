package com.reelapse.app.domain

import android.content.Context
import android.content.Intent
import androidx.compose.ui.text.font.FontVariation
import android.provider.Settings

fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    context.startActivity(intent)
}