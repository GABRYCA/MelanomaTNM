package it.uninsubria.melanomatnm.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import it.uninsubria.melanomatnm.viewmodel.MelanomaViewModel
import it.uninsubria.melanomatnm.viewmodel.Screen
import melanomatnm.shared.generated.resources.Res
import melanomatnm.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun ModernBottomBar(viewModel: MelanomaViewModel, isDark: Boolean) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    val isHome = currentScreen is Screen.Calculator
    val isList = currentScreen !is Screen.Calculator

    val backgroundColor by animateColorAsState(
        targetValue = if (isDark) Color(0xFF16111C) else MaterialTheme.colorScheme.primaryContainer,
        animationSpec = tween(500),
        label = "barBackground"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .width(210.dp)
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            color = backgroundColor,
            border = BorderStroke(
                0.5.dp,
                if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f)
            ),
            shadowElevation = 15.dp
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val maxWidth = maxWidth
                val itemWidth = maxWidth / 3

                val targetTargetX = if (isHome) itemWidth else itemWidth * 2

                val animX by animateDpAsState(
                    targetValue = targetTargetX,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "liquidX"
                )

                Box(
                    modifier = Modifier
                        .offset(x = animX)
                        .size(itemWidth, 64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                (if (isDark) Color.White else MaterialTheme.colorScheme.surface).copy(
                                    alpha = 0.15f
                                ),
                                CircleShape
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // TEMA
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = { viewModel.toggleDarkMode() }) {
                            Icon(
                                if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = null,
                                tint = if (isDark) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // HOME
                    val homeScale by animateFloatAsState(
                        if (isHome) 1.2f else 1f,
                        label = "homeScale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.navigateTo(Screen.Calculator) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Home,
                            contentDescription = stringResource(Res.string.btn_home),
                            tint = if (isHome) (if (isDark) Color.White else MaterialTheme.colorScheme.primary) else (if (isDark) Color.White.copy(
                                alpha = 0.4f
                            ) else MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer(scaleX = homeScale, scaleY = homeScale)
                        )
                    }

                    // STORICO
                    val listScale by animateFloatAsState(
                        if (isList) 1.2f else 1f,
                        label = "listScale"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.navigateTo(Screen.PatientsList) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = stringResource(Res.string.btn_history_tab),
                            tint = if (isList) (if (isDark) Color.White else MaterialTheme.colorScheme.primary) else (if (isDark) Color.White.copy(
                                alpha = 0.4f
                            ) else MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier
                                .size(24.dp)
                                .graphicsLayer(scaleX = listScale, scaleY = listScale)
                        )
                    }
                }
            }
        }
    }
}
