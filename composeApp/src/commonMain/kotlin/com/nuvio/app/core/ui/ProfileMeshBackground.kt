package com.nuvio.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** The page behind the profile list is one large door sign. */
@Composable
fun ProfileMeshBackground(
    @Suppress("UNUSED_PARAMETER") profileColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(Color.Black).padding(16.dp)) {
        Box(Modifier.fillMaxSize().signFrame(radius = 14.dp))
    }
}
