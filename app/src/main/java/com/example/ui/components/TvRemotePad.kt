package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.TvRemoteAction
import com.example.ui.theme.LocalControllerPalette

@Composable
fun TvRemotePad(
    hapticsEnabled: Boolean,
    onAction: (TvRemoteAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current

    fun trigger(action: TvRemoteAction) {
        if (hapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        onAction(action)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Utility Row: Power, Menu, Mute
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RemoteRoundButton(
                    icon = Icons.Rounded.PowerSettingsNew,
                    label = "Power",
                    tint = palette.statusError,
                    onClick = { trigger(TvRemoteAction.POWER) },
                    modifier = Modifier.testTag("tv_power_btn")
                )
                RemoteRoundButton(
                    icon = Icons.Rounded.Menu,
                    label = "Menú",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = { trigger(TvRemoteAction.MENU) },
                    modifier = Modifier.testTag("tv_menu_btn")
                )
                RemoteRoundButton(
                    icon = Icons.AutoMirrored.Rounded.VolumeOff,
                    label = "Silencio",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = { trigger(TvRemoteAction.MUTE) },
                    modifier = Modifier.testTag("tv_mute_btn")
                )
            }

            // Circular TV D-Pad Navigation Wheel
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, palette.shellStroke),
                tonalElevation = 4.dp,
                modifier = Modifier.size(228.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    RemoteDirIcon(
                        icon = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Arriba",
                        onClick = { trigger(TvRemoteAction.DPAD_UP) },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .testTag("tv_up_btn")
                    )
                    RemoteDirIcon(
                        icon = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Abajo",
                        onClick = { trigger(TvRemoteAction.DPAD_DOWN) },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .testTag("tv_down_btn")
                    )
                    RemoteDirIcon(
                        icon = Icons.Rounded.KeyboardArrowLeft,
                        contentDescription = "Izquierda",
                        onClick = { trigger(TvRemoteAction.DPAD_LEFT) },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .testTag("tv_left_btn")
                    )
                    RemoteDirIcon(
                        icon = Icons.Rounded.KeyboardArrowRight,
                        contentDescription = "Derecha",
                        onClick = { trigger(TvRemoteAction.DPAD_RIGHT) },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .testTag("tv_right_btn")
                    )

                    Surface(
                        shape = CircleShape,
                        color = palette.profileAccent,
                        modifier = Modifier
                            .size(84.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .clickable { trigger(TvRemoteAction.DPAD_OK) }
                            .testTag("tv_ok_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "OK",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Back & Home TV Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RemoteWideButton(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    label = "Atrás",
                    onClick = { trigger(TvRemoteAction.BACK) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tv_back_btn")
                )
                RemoteWideButton(
                    icon = Icons.Rounded.Home,
                    label = "Inicio TV",
                    onClick = { trigger(TvRemoteAction.HOME) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tv_home_btn")
                )
            }

            // Volume & Channel Rockers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RockerControl(
                    title = "VOL",
                    onPlus = { trigger(TvRemoteAction.VOL_UP) },
                    onMinus = { trigger(TvRemoteAction.VOL_DOWN) },
                    modifier = Modifier.weight(1f)
                )
                RockerControl(
                    title = "CH",
                    onPlus = { trigger(TvRemoteAction.CH_UP) },
                    onMinus = { trigger(TvRemoteAction.CH_DOWN) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Media Playback Bar
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, palette.shellStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RemoteDirIcon(
                        icon = Icons.Rounded.SkipPrevious,
                        contentDescription = "Anterior",
                        onClick = { trigger(TvRemoteAction.PREV) }
                    )
                    Surface(
                        shape = CircleShape,
                        color = palette.profileContainer,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .clickable { trigger(TvRemoteAction.PLAY_PAUSE) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Reproducir o pausar",
                                tint = palette.profileGlow
                            )
                        }
                    }
                    RemoteDirIcon(
                        icon = Icons.Rounded.SkipNext,
                        contentDescription = "Siguiente",
                        onClick = { trigger(TvRemoteAction.NEXT) }
                    )
                }
            }
        }
    }
}

@Composable
fun QuickTvMiniBar(
    hapticsEnabled: Boolean,
    onAction: (TvRemoteAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val haptics = LocalHapticFeedback.current

    fun fire(action: TvRemoteAction) {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onAction(action)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = palette.shellPadSurface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, palette.shellStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            MiniIconTap(Icons.AutoMirrored.Rounded.ArrowBack, "Atrás TV") { fire(TvRemoteAction.BACK) }
            MiniIconTap(Icons.Rounded.Home, "Inicio TV") { fire(TvRemoteAction.HOME) }
            MiniIconTap(Icons.Rounded.Remove, "Bajar volumen") { fire(TvRemoteAction.VOL_DOWN) }
            MiniIconTap(Icons.AutoMirrored.Rounded.VolumeUp, "Subir volumen") { fire(TvRemoteAction.VOL_UP) }
        }
    }
}

@Composable
private fun MiniIconTap(icon: ImageVector, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun RemoteRoundButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = modifier
                .size(56.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, palette.shellStroke)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RemoteDirIcon(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun RemoteWideButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Surface(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.shellStroke)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun RockerControl(
    title: String,
    onPlus: () -> Unit,
    onMinus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.shellStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clickable(onClick = onMinus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Menos $title")
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .clickable(onClick = onPlus),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Más $title")
            }
        }
    }
}
