package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ControllerProfile
import com.example.ui.theme.KeyboardBright
import com.example.ui.theme.LocalControllerPalette

@Composable
fun ProfileSelectorRow(
    selectedProfile: ControllerProfile,
    onSelectProfile: (ControllerProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileCard(
                profile = ControllerProfile.PLAYSTATION,
                title = stringResource(R.string.profile_playstation),
                subtitle = stringResource(R.string.profile_playstation_sub),
                selected = selectedProfile == ControllerProfile.PLAYSTATION,
                onClick = { onSelectProfile(ControllerProfile.PLAYSTATION) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_playstation_card")
            )
            ProfileCard(
                profile = ControllerProfile.XBOX,
                title = stringResource(R.string.profile_xbox),
                subtitle = stringResource(R.string.profile_xbox_sub),
                selected = selectedProfile == ControllerProfile.XBOX,
                onClick = { onSelectProfile(ControllerProfile.XBOX) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_xbox_card")
            )
        }

        ProfileCard(
            profile = ControllerProfile.KEYBOARD_MOUSE,
            title = stringResource(R.string.profile_keyboard),
            subtitle = stringResource(R.string.profile_keyboard_sub),
            selected = selectedProfile == ControllerProfile.KEYBOARD_MOUSE,
            onClick = { onSelectProfile(ControllerProfile.KEYBOARD_MOUSE) },
            isWide = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_keyboard_card")
        )
    }
}

@Composable
private fun ProfileCard(
    profile: ControllerProfile,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false
) {
    val palette = LocalControllerPalette.current
    val accent = when (profile) {
        ControllerProfile.PLAYSTATION -> palette.psCross
        ControllerProfile.XBOX -> palette.xboxA
        ControllerProfile.KEYBOARD_MOUSE -> KeyboardBright
    }
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent else palette.shellStroke,
        label = "profileBorder"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.98f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "profileScale"
    )

    Surface(
        modifier = modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) palette.shellPadSurface else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderColor),
        tonalElevation = if (selected) 6.dp else 1.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (selected) {
                        Brush.verticalGradient(
                            colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent)
                        )
                    } else {
                        Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                    }
                )
                .padding(if (isWide) 14.dp else 16.dp)
        ) {
            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KeyboardMouseEmblem(modifier = Modifier.size(38.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Perfil activo",
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (profile == ControllerProfile.PLAYSTATION) {
                            PlayStationEmblem(modifier = Modifier.size(36.dp))
                        } else {
                            XboxEmblem(modifier = Modifier.size(36.dp))
                        }

                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Perfil activo",
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            minLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeyboardMouseEmblem(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(KeyboardBright.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Keyboard,
            contentDescription = null,
            tint = KeyboardBright,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun PlayStationEmblem(modifier: Modifier = Modifier) {
    val palette = LocalControllerPalette.current
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(palette.psCross.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            val w = size.width
            val h = size.height
            val q = w * 0.28f

            val tri = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.64f, h * 0.34f)
                lineTo(w * 0.36f, h * 0.34f)
                close()
            }
            drawPath(tri, color = palette.psTriangle, style = stroke)

            drawCircle(
                color = palette.psCircle,
                radius = q * 0.48f,
                center = Offset(w * 0.78f, h * 0.50f),
                style = stroke
            )

            val cx = w * 0.5f
            val cy = h * 0.78f
            val r = q * 0.44f
            drawLine(palette.psCross, Offset(cx - r, cy - r), Offset(cx + r, cy + r), strokeWidth = stroke.width, cap = StrokeCap.Round)
            drawLine(palette.psCross, Offset(cx + r, cy - r), Offset(cx - r, cy + r), strokeWidth = stroke.width, cap = StrokeCap.Round)

            val sx = w * 0.22f
            val sy = h * 0.50f
            val sr = q * 0.44f
            drawRect(
                color = palette.psSquare,
                topLeft = Offset(sx - sr, sy - sr),
                size = androidx.compose.ui.geometry.Size(sr * 2f, sr * 2f),
                style = stroke
            )
        }
    }
}

@Composable
fun XboxEmblem(modifier: Modifier = Modifier) {
    val palette = LocalControllerPalette.current
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(palette.xboxA.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(22.dp)) {
            val strokeW = 2.6.dp.toPx()
            drawCircle(
                color = palette.xboxA,
                style = Stroke(width = 1.8.dp.toPx())
            )
            val inset = size.width * 0.24f
            drawLine(
                color = palette.xboxA,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
            drawLine(
                color = palette.xboxA,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun CompactProfilePill(
    profile: ControllerProfile,
    onToggleProfile: (ControllerProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = palette.shellPadSurface,
        border = BorderStroke(1.dp, palette.shellStroke)
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileChipItem(
                label = "PS",
                selected = profile == ControllerProfile.PLAYSTATION,
                activeColor = palette.psCross,
                onClick = { onToggleProfile(ControllerProfile.PLAYSTATION) },
                modifier = Modifier.testTag("switch_profile_ps")
            )
            Spacer(modifier = Modifier.width(2.dp))
            ProfileChipItem(
                label = "XBOX",
                selected = profile == ControllerProfile.XBOX,
                activeColor = palette.xboxA,
                onClick = { onToggleProfile(ControllerProfile.XBOX) },
                modifier = Modifier.testTag("switch_profile_xbox")
            )
            Spacer(modifier = Modifier.width(2.dp))
            ProfileChipItem(
                label = "KB",
                selected = profile == ControllerProfile.KEYBOARD_MOUSE,
                activeColor = KeyboardBright,
                onClick = { onToggleProfile(ControllerProfile.KEYBOARD_MOUSE) },
                modifier = Modifier.testTag("switch_profile_keyboard")
            )
        }
    }
}

@Composable
private fun ProfileChipItem(
    label: String,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) activeColor.copy(alpha = 0.24f) else Color.Transparent,
        label = "chipBg"
    )
    val textCol by animateColorAsState(
        targetValue = if (selected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "chipText"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textCol
        )
    }
}
