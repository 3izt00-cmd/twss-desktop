package com.nuvio.app.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import com.nuvio.app.controller.ControllerFocusZone
import com.nuvio.app.controller.controllerFocusable
import org.jetbrains.compose.resources.painterResource
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nuvio.app.core.ui.jelly.JellyNavigationBar
import com.nuvio.app.features.settings.NavBarStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect

/** Height of the sign that runs across the top of the window. */
internal val DesktopNavigationBarHeight = 76.dp

/** Extra tab width when labels are open; the phone-style bar still uses it. */
internal val DesktopNavLabelExpansion = 64.dp

@Composable
internal fun DesktopNavigationBar(
    items: List<FloatingNavigationItem>,
    modifier: Modifier = Modifier,
    scrollState: NuvioNavBarScrollState? = null,
    hazeState: HazeState? = null,
    contentPadding: PaddingValues = PaddingValues(top = 10.dp, bottom = 8.dp),
    navBarStyle: NavBarStyle = NavBarStyle.ADAPTIVE,
    isHeroEnabled: Boolean = false,
    profileSwitcherOpen: Boolean = false,
    windowWidth: Dp? = null,
    glowEnabled: Boolean = true,
) {
    if (items.isEmpty()) return
    val tokens = MaterialTheme.nuvio
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .nuvioTrackTopBarFocus()
            .background(tokens.colors.background)
            .padding(contentPadding)
            .height(DesktopNavigationBarHeight)
            .signRule(),
    ) {
        val showBrand = maxWidth >= 980.dp
        val showLabels = maxWidth >= 640.dp
        Box(Modifier.matchParentSize().nuvioConsumePointerEvents())
        if (showBrand) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OfficeSignMark(size = 52.dp)
                Text(
                    text = "That\u2019s What\nShe Said",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Row(
            modifier = Modifier.align(Alignment.Center).padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                OfficeTab(
                    item = item,
                    showLabel = showLabels,
                    focusId = "top_nav_" + when (index) {
                        0 -> "home"
                        1 -> "search"
                        2 -> "library"
                        3 -> "settings"
                        else -> "item_$index"
                    },
                )
            }
        }
        Row(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (items.first().selected) {
                FullscreenActionButton(
                    buttonSize = 40.dp,
                    iconSize = 22.dp,
                    contentColor = tokens.colors.textPrimary,
                )
            }
            items.last().let { item -> item.content?.invoke(item.onClick) }
        }
    }
}

@Composable
private fun OfficeTab(
    item: FloatingNavigationItem,
    showLabel: Boolean,
    focusId: String,
) {
    val tokens = MaterialTheme.nuvio
    val color = if (item.selected) tokens.colors.onAccent else tokens.colors.textSecondary
    Row(
        modifier = Modifier
            .height(54.dp)
            .controllerFocusable(
                id = focusId,
                zone = ControllerFocusZone.Navigation,
                groupKey = "top_nav",
                shape = SignCorner,
                cornerRadius = 5.dp,
                selectLabel = item.label,
                onSelect = item.onClick,
            )
            .then(
                if (item.selected) {
                    Modifier.background(tokens.colors.accent, SpeechBubbleShape(BubbleTail.BottomCenter))
                } else {
                    Modifier
                },
            )
            .nuvioFocusBorder(SignCorner)
            .selectable(selected = item.selected, role = Role.Tab, onClick = item.onClick)
            .padding(start = 18.dp, end = 18.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val drawable = item.drawable
        if (drawable != null) {
            Icon(painterResource(drawable), contentDescription = item.label, tint = color, modifier = Modifier.size(20.dp))
        } else {
            Icon(item.icon ?: Icons.Filled.Settings, contentDescription = item.label, tint = color, modifier = Modifier.size(20.dp))
        }
        if (showLabel) {
            Text(
                text = item.label,
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}

internal fun desktopNavigationLabelFraction(
    style: NavBarStyle,
    isHomeSelected: Boolean,
    isHeroEnabled: Boolean,
    isHovered: Boolean,
    profileSwitcherOpen: Boolean,
    isScrolledAwayFromTop: Boolean,
): Float = when (style) {
    NavBarStyle.EXPANDED -> 1f
    NavBarStyle.COMPACT -> 0f
    else -> when {
        isHovered || profileSwitcherOpen -> 1f
        isHomeSelected && isHeroEnabled -> 0f
        isHomeSelected && isScrolledAwayFromTop -> 0f
        else -> 1f
    }
}
