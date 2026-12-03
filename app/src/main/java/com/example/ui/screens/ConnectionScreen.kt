package com.example.ui.screens

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ControllerProfile
import com.example.model.DeviceCategory
import com.example.model.TvBluetoothDevice
import com.example.model.TvConnectionState
import com.example.ui.components.ProfileSelectorRow
import com.example.ui.theme.LocalControllerPalette
import com.example.viewmodel.MainUiState

@Composable
fun ConnectionScreen(
    uiState: MainUiState,
    requiredPermissions: Array<String>,
    onPermissionsResult: () -> Unit,
    onSelectProfile: (ControllerProfile) -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onConnectDevice: (String) -> Unit,
    onDisconnect: () -> Unit,
    onOpenController: () -> Unit,
    onOpenPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onPermissionsResult()
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onPermissionsResult()
    }

    val discoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        onPermissionsResult()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                palette.profileGlow.copy(alpha = 0.16f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.08f),
                            radius = size.width * 0.85f
                        )
                    )
                },
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.profileContainer,
                            border = BorderStroke(1.dp, palette.profileGlow.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (uiState.connectionState) {
                                                is TvConnectionState.Connected -> palette.statusConnected
                                                is TvConnectionState.Connecting -> palette.statusConnecting
                                                else -> palette.profileGlow
                                            }
                                        )
                                )
                                Text(
                                    text = stringResource(R.string.connect_step_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.profileGlow
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.connect_title),
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = stringResource(R.string.connect_subtitle),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Step A: PlayStation or Xbox Profile Choice
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.profile_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        ProfileSelectorRow(
                            selectedProfile = uiState.profile,
                            onSelectProfile = onSelectProfile
                        )
                    }
                }

                // Connected Banner if already connected
                if (uiState.connectionState is TvConnectionState.Connected) {
                    item {
                        val connectedDevice = uiState.connectionState.device
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.statusConnected.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, palette.statusConnected.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BluetoothConnected,
                                        contentDescription = null,
                                        tint = palette.statusConnected,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${stringResource(R.string.status_connected_prefix)} ${connectedDevice.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = connectedDevice.address,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = onOpenController,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("open_controller_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.statusConnected
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsEsports,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.action_open_controller))
                                    }
                                    OutlinedButton(
                                        onClick = onDisconnect,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("disconnect_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LinkOff,
                                            contentDescription = stringResource(R.string.action_disconnect),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Error Banner
                if (uiState.connectionState is TvConnectionState.Error) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.statusError.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, palette.statusError.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = palette.statusError
                                )
                                Text(
                                    text = uiState.connectionState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Hardware / Permission / BT Enabled Gates
                when {
                    !uiState.btHardwareAvailable -> {
                        item {
                            StatusActionCard(
                                icon = Icons.Rounded.BluetoothDisabled,
                                title = stringResource(R.string.bt_unavailable_title),
                                description = stringResource(R.string.bt_unavailable_desc),
                                accentColor = palette.statusWarning,
                                buttonText = null,
                                onAction = null
                            )
                        }
                    }

                    !uiState.hasPermissions -> {
                        item {
                            StatusActionCard(
                                icon = Icons.Rounded.Bluetooth,
                                title = stringResource(R.string.bt_permission_needed),
                                description = stringResource(R.string.bt_permission_desc),
                                accentColor = palette.profileGlow,
                                buttonText = stringResource(R.string.bt_grant_permission),
                                onAction = { permissionLauncher.launch(requiredPermissions) },
                                buttonTestTag = "grant_bluetooth_permission_button"
                            )
                        }
                    }

                    !uiState.btEnabled -> {
                        item {
                            StatusActionCard(
                                icon = Icons.Rounded.BluetoothDisabled,
                                title = stringResource(R.string.bt_disabled_title),
                                description = stringResource(R.string.bt_disabled_desc),
                                accentColor = palette.statusWarning,
                                buttonText = stringResource(R.string.bt_enable_action),
                                onAction = {
                                    enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                                },
                                buttonTestTag = "enable_bluetooth_button"
                            )
                        }
                    }

                    else -> {
                        // Scan & Discoverable Controls
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (uiState.isScanning) onStopScan() else onStartScan()
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("scan_tv_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.profileAccent,
                                        contentColor = Color.White
                                    )
                                ) {
                                    if (uiState.isScanning) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.bt_scanning))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(stringResource(R.string.bt_scan_tvs))
                                    }
                                }

                                FilledTonalButton(
                                    onClick = {
                                        val intent = Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).apply {
                                            putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 120)
                                        }
                                        discoverableLauncher.launch(intent)
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("make_discoverable_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.bt_make_discoverable))
                                }
                            }
                        }

                        // Tip for Android TV / Smart TV
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, palette.shellStroke)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = palette.profileGlow,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.tv_guide_tip),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Paired devices
                        if (uiState.pairedDevices.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.paired_tvs_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            itemsIndexed(
                                items = uiState.pairedDevices,
                                key = { _, d -> "paired_${d.address}" }
                            ) { index, device ->
                                BluetoothDeviceRow(
                                    device = device,
                                    connectionState = uiState.connectionState,
                                    onConnect = { onConnectDevice(device.address) },
                                    modifier = Modifier.testTag("paired_device_$index")
                                )
                            }
                        }

                        // Nearby / Discovered devices
                        if (uiState.discoveredDevices.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.nearby_tvs_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            itemsIndexed(
                                items = uiState.discoveredDevices,
                                key = { _, d -> "nearby_${d.address}" }
                            ) { index, device ->
                                BluetoothDeviceRow(
                                    device = device,
                                    connectionState = uiState.connectionState,
                                    onConnect = { onConnectDevice(device.address) },
                                    modifier = Modifier.testTag("nearby_device_$index")
                                )
                            }
                        }

                        // Empty state when no paired or discovered devices
                        if (uiState.pairedDevices.isEmpty() && uiState.discoveredDevices.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, palette.shellStroke)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.BluetoothSearching,
                                            contentDescription = null,
                                            tint = palette.profileGlow,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.no_devices_found),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Secondary offline layout preview button (when not connected yet)
                item {
                    AnimatedVisibility(visible = uiState.connectionState !is TvConnectionState.Connected) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            TextButton(
                                onClick = onOpenPreview,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("preview_controller_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.action_preview_controller))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    accentColor: Color,
    buttonText: String?,
    onAction: (() -> Unit)?,
    buttonTestTag: String? = null
) {
    val palette = LocalControllerPalette.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, palette.shellStroke)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (buttonText != null && onAction != null) {
                Button(
                    onClick = onAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .then(
                            if (buttonTestTag != null) Modifier.testTag(buttonTestTag) else Modifier
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accentColor,
                        contentColor = Color.Black
                    )
                ) {
                    Text(buttonText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BluetoothDeviceRow(
    device: TvBluetoothDevice,
    connectionState: TvConnectionState,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalControllerPalette.current
    val isConnected = connectionState is TvConnectionState.Connected &&
        connectionState.device.address == device.address
    val isConnecting = connectionState is TvConnectionState.Connecting &&
        connectionState.device.address == device.address

    val icon = when (device.category) {
        DeviceCategory.TV -> Icons.Rounded.Tv
        DeviceCategory.AUDIO_VIDEO -> Icons.Rounded.Speaker
        DeviceCategory.COMPUTER -> Icons.Rounded.Computer
        DeviceCategory.OTHER -> Icons.Rounded.DevicesOther
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isConnected) 1.5.dp else 1.dp,
            color = if (isConnected) palette.statusConnected else palette.shellStroke
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (device.category == DeviceCategory.TV) {
                            palette.profileGlow.copy(alpha = 0.16f)
                        } else {
                            palette.shellPadSurface
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (device.category == DeviceCategory.TV) {
                        palette.profileGlow
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = device.address,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (device.rssi != null) {
                        Text(
                            text = "${device.rssi} dBm",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.profileGlow
                        )
                    }
                }
            }

            when {
                isConnected -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = palette.statusConnected,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_connected),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.statusConnected
                        )
                    }
                }

                isConnecting -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            text = stringResource(R.string.action_connecting),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                else -> {
                    FilledTonalButton(
                        onClick = onConnect,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = if (device.isBonded) {
                                stringResource(R.string.action_connect)
                            } else {
                                stringResource(R.string.action_pair)
                            }
                        )
                    }
                }
            }
        }
    }
}
