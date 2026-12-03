package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppScreen
import com.example.model.ControlMode
import com.example.model.ControllerProfile
import com.example.ui.screens.ConnectionScreen
import com.example.ui.screens.ControllerScreen
import com.example.ui.theme.TvGamePadTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val targetOrientation = if (
                uiState.currentScreen == AppScreen.CONTROLLER &&
                uiState.controlMode == ControlMode.GAMEPAD
            ) {
                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }

            LaunchedEffect(targetOrientation) {
                if (requestedOrientation != targetOrientation) {
                    requestedOrientation = targetOrientation
                }
            }

            TvGamePadTheme(profile = uiState.profile) {
                Crossfade(
                    targetState = uiState.currentScreen,
                    animationSpec = tween(220),
                    label = "screenTransition"
                ) { screen ->
                    when (screen) {
                        AppScreen.CONNECTION -> {
                            ConnectionScreen(
                                uiState = uiState,
                                requiredPermissions = viewModel.requiredBluetoothPermissions(),
                                onPermissionsResult = viewModel::refreshBluetoothState,
                                onSelectProfile = viewModel::selectProfile,
                                onStartScan = viewModel::startScan,
                                onStopScan = viewModel::stopScan,
                                onConnectDevice = viewModel::connectToDevice,
                                onDisconnect = viewModel::disconnect,
                                onOpenController = { viewModel.openControllerScreen(preview = false) },
                                onOpenPreview = { viewModel.openControllerScreen(preview = true) }
                            )
                        }

                        AppScreen.CONTROLLER -> {
                            ControllerScreen(
                                uiState = uiState,
                                onBackToConnection = viewModel::navigateBackToConnection,
                                onSelectProfile = viewModel::selectProfile,
                                onSelectMode = viewModel::setControlMode,
                                onToggleHaptics = viewModel::setHapticsEnabled,
                                onToggleEditMode = viewModel::toggleEditMode,
                                onExitEditMode = viewModel::exitEditMode,
                                onSelectEditElement = viewModel::selectEditElement,
                                onMoveElementBy = viewModel::moveElementBy,
                                onSetElementScale = viewModel::setElementScale,
                                onSetElementVisible = viewModel::setElementVisible,
                                onShowRemapDialog = viewModel::setShowRemapDialog,
                                onMapButton = viewModel::setButtonMapping,
                                onUpdateStickTuning = viewModel::setStickTuning,
                                onResetCustomizations = viewModel::resetCustomizations,
                                onLeftStickMove = viewModel::updateLeftStick,
                                onRightStickMove = viewModel::updateRightStick,
                                onButtonStateChange = viewModel::setButtonPressed,
                                onDpadChange = viewModel::setDpadDirection,
                                onTvRemoteAction = viewModel::sendTvRemoteAction,
                                onMouseMove = viewModel::sendMouseMove,
                                onMouseScroll = viewModel::sendMouseScroll,
                                onMouseButtonChange = viewModel::setMouseButtonPressed,
                                onMouseLeftClick = viewModel::sendMouseLeftClick,
                                onKeyPressChange = viewModel::setKeyPressed,
                                onKeyTap = viewModel::sendKeyTap
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshBluetoothState()
    }

    override fun onPause() {
        super.onPause()
        viewModel.resetGamepadInputs()
    }
}
