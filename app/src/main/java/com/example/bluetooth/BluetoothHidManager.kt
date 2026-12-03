package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.DeviceCategory
import com.example.model.GamepadState
import com.example.model.TvBluetoothDevice
import com.example.model.TvConnectionState
import com.example.model.TvRemoteAction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

class BluetoothHidManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter
    private val executor = Executors.newSingleThreadExecutor()

    private var hidDevice: BluetoothHidDevice? = null
    private var connectedBtDevice: BluetoothDevice? = null
    private var pendingConnectAddress: String? = null
    private var receiverRegistered = false

    private val _btHardwareAvailable = MutableStateFlow(bluetoothAdapter != null)
    val btHardwareAvailable: StateFlow<Boolean> = _btHardwareAvailable.asStateFlow()

    private val _btEnabled = MutableStateFlow(false)
    val btEnabled: StateFlow<Boolean> = _btEnabled.asStateFlow()

    private val _hasPermissions = MutableStateFlow(false)
    val hasPermissions: StateFlow<Boolean> = _hasPermissions.asStateFlow()

    private val _isHidSupported = MutableStateFlow(Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
    val isHidSupported: StateFlow<Boolean> = _isHidSupported.asStateFlow()

    private val _isHidRegistered = MutableStateFlow(false)
    val isHidRegistered: StateFlow<Boolean> = _isHidRegistered.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<TvBluetoothDevice>>(emptyList())
    val pairedDevices: StateFlow<List<TvBluetoothDevice>> = _pairedDevices.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<TvBluetoothDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<TvBluetoothDevice>> = _discoveredDevices.asStateFlow()

    private val _connectionState = MutableStateFlow<TvConnectionState>(TvConnectionState.Disconnected)
    val connectionState: StateFlow<TvConnectionState> = _connectionState.asStateFlow()

    private val discoveredMap = linkedMapOf<String, TvBluetoothDevice>()

    private val receiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                BluetoothAdapter.ACTION_STATE_CHANGED -> {
                    val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                    _btEnabled.value = (state == BluetoothAdapter.STATE_ON)
                    if (_btEnabled.value) {
                        refreshDevicesAndProxy()
                    } else {
                        _isScanning.value = false
                        _isHidRegistered.value = false
                        connectedBtDevice = null
                        _connectionState.value = TvConnectionState.Disconnected
                    }
                }

                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    _isScanning.value = true
                }

                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    _isScanning.value = false
                }

                BluetoothDevice.ACTION_FOUND -> {
                    if (!hasConnectPermission()) return
                    val device = getParcelableDevice(intent) ?: return
                    val address = device.address ?: return
                    val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE)
                        .takeIf { it != Short.MIN_VALUE }?.toInt()
                    val mapped = mapDevice(device, rssi)
                    if (!mapped.isBonded) {
                        discoveredMap[address] = mapped
                        _discoveredDevices.value = discoveredMap.values.sortedBy { it.categoryPriority() }
                    }
                }

                BluetoothDevice.ACTION_BOND_STATE_CHANGED -> {
                    if (!hasConnectPermission()) return
                    val device = getParcelableDevice(intent) ?: return
                    val bondState = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, BluetoothDevice.BOND_NONE)
                    if (bondState == BluetoothDevice.BOND_BONDED) {
                        discoveredMap.remove(device.address)
                        _discoveredDevices.value = discoveredMap.values.toList()
                        loadPairedDevices()
                        if (pendingConnectAddress == device.address) {
                            pendingConnectAddress = null
                            connectToDevice(device.address)
                        }
                    } else if (bondState == BluetoothDevice.BOND_NONE && pendingConnectAddress == device.address) {
                        pendingConnectAddress = null
                        _connectionState.value = TvConnectionState.Error("No se pudo vincular con el TV.")
                    }
                }
            }
        }
    }

    private val hidCallback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        object : BluetoothHidDevice.Callback() {
            override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
                scope.launch {
                    _isHidRegistered.value = registered
                    if (registered && pluggedDevice != null && hasConnectPermission()) {
                        val mapped = safeMapDevice(pluggedDevice)
                        if (mapped != null) {
                            connectedBtDevice = pluggedDevice
                            _connectionState.value = TvConnectionState.Connected(mapped)
                        }
                    }
                }
            }

            @SuppressLint("MissingPermission")
            override fun onConnectionStateChanged(device: BluetoothDevice, state: Int) {
                scope.launch {
                    val mapped = safeMapDevice(device) ?: TvBluetoothDevice(
                        name = "Smart TV",
                        address = device.address,
                        isBonded = true,
                        category = DeviceCategory.TV
                    )
                    when (state) {
                        BluetoothProfile.STATE_CONNECTED -> {
                            connectedBtDevice = device
                            _connectionState.value = TvConnectionState.Connected(mapped)
                        }

                        BluetoothProfile.STATE_CONNECTING -> {
                            _connectionState.value = TvConnectionState.Connecting(mapped)
                        }

                        BluetoothProfile.STATE_DISCONNECTED -> {
                            if (connectedBtDevice?.address == device.address) {
                                connectedBtDevice = null
                            }
                            if (_connectionState.value is TvConnectionState.Connecting) {
                                _connectionState.value = TvConnectionState.Error(
                                    "El TV rechazó o cerró la conexión. Verifica que esté encendido y emparejado."
                                )
                            } else {
                                _connectionState.value = TvConnectionState.Disconnected
                            }
                        }
                    }
                }
            }
        }
    } else null

    private val profileListener = object : BluetoothProfile.ServiceListener {
        @SuppressLint("MissingPermission")
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = proxy as? BluetoothHidDevice
                registerHidApp()
            }
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.HID_DEVICE) {
                hidDevice = null
                _isHidRegistered.value = false
                connectedBtDevice = null
                _connectionState.value = TvConnectionState.Disconnected
            }
        }
    }

    fun initialize() {
        if (!receiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
                addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
                addAction(BluetoothDevice.ACTION_BOND_STATE_CHANGED)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                context.registerReceiver(receiver, filter)
            }
            receiverRegistered = true
        }
        refreshState()
    }

    fun refreshState() {
        _btHardwareAvailable.value = bluetoothAdapter != null
        _hasPermissions.value = hasRequiredPermissions()
        _btEnabled.value = try {
            bluetoothAdapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }
        if (_hasPermissions.value && _btEnabled.value) {
            refreshDevicesAndProxy()
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_ADVERTISE
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun refreshDevicesAndProxy() {
        loadPairedDevices()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && hidDevice == null) {
            try {
                bluetoothAdapter?.getProfileProxy(context, profileListener, BluetoothProfile.HID_DEVICE)
            } catch (_: SecurityException) {
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && !_isHidRegistered.value) {
            registerHidApp()
        }
    }

    @SuppressLint("MissingPermission")
    private fun registerHidApp() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val device = hidDevice ?: return
        val callback = hidCallback ?: return
        if (!hasConnectPermission()) return
        try {
            val sdp = BluetoothHidDeviceAppSdpSettings(
                "TV GamePad",
                "Control remoto y mando inalámbrico para Android TV / Smart TV",
                "TV GamePad",
                BluetoothHidDevice.SUBCLASS1_COMBO,
                HidReportDescriptor.DESCRIPTOR
            )
            device.registerApp(sdp, null, null, executor, callback)
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun loadPairedDevices() {
        if (!hasConnectPermission()) return
        try {
            val bonded = bluetoothAdapter?.bondedDevices.orEmpty()
                .map { mapDevice(it, null) }
                .sortedWith(compareBy<TvBluetoothDevice> { it.categoryPriority() }.thenBy { it.name })
            _pairedDevices.value = bonded
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (!hasScanPermission() || bluetoothAdapter == null || !_btEnabled.value) return
        try {
            discoveredMap.clear()
            _discoveredDevices.value = emptyList()
            if (bluetoothAdapter.isDiscovering) {
                bluetoothAdapter.cancelDiscovery()
            }
            bluetoothAdapter.startDiscovery()
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!hasScanPermission() || bluetoothAdapter == null) return
        try {
            if (bluetoothAdapter.isDiscovering) {
                bluetoothAdapter.cancelDiscovery()
            }
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun connectToDevice(address: String) {
        if (!hasConnectPermission() || bluetoothAdapter == null) return
        stopScan()
        try {
            val btDevice = bluetoothAdapter.getRemoteDevice(address)
            val mapped = mapDevice(btDevice, null)
            if (btDevice.bondState != BluetoothDevice.BOND_BONDED) {
                pendingConnectAddress = address
                _connectionState.value = TvConnectionState.Connecting(mapped)
                btDevice.createBond()
                return
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val hid = hidDevice
                if (hid == null || !_isHidRegistered.value) {
                    _connectionState.value = TvConnectionState.Error(
                        "Perfil HID Bluetooth aún inicializando. Intenta de nuevo en un segundo."
                    )
                    refreshDevicesAndProxy()
                    return
                }
                _connectionState.value = TvConnectionState.Connecting(mapped)
                val initiated = hid.connect(btDevice)
                if (!initiated) {
                    _connectionState.value = TvConnectionState.Error(
                        "No se pudo iniciar la conexión HID con ${mapped.name}. Asegúrate de que el TV esté encendido y listo."
                    )
                }
            } else {
                _connectionState.value = TvConnectionState.Error(
                    "Android 9 (API 28) o superior es requerido para modo mando Bluetooth HID."
                )
            }
        } catch (e: Exception) {
            _connectionState.value = TvConnectionState.Error(
                e.localizedMessage ?: "Error al conectar por Bluetooth."
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        if (!hasConnectPermission()) return
        try {
            sendGamepadReport(GamepadState())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                connectedBtDevice?.let { hidDevice?.disconnect(it) }
            }
        } catch (_: SecurityException) {
        } finally {
            connectedBtDevice = null
            _connectionState.value = TvConnectionState.Disconnected
        }
    }

    @SuppressLint("MissingPermission")
    fun sendGamepadReport(state: GamepadState) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedBtDevice ?: return
        val hid = hidDevice ?: return
        if (!hasConnectPermission()) return
        try {
            hid.sendReport(
                host,
                HidReportDescriptor.REPORT_ID_GAMEPAD,
                HidReportDescriptor.encodeGamepadReport(state)
            )
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun sendTvRemoteAction(action: TvRemoteAction) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedBtDevice ?: return
        val hid = hidDevice ?: return
        if (!hasConnectPermission()) return

        val consumerUsage = HidReportDescriptor.consumerUsageFor(action)
        val keyboardUsage = HidReportDescriptor.keyboardUsageFor(action)

        scope.launch {
            try {
                if (consumerUsage != null) {
                    hid.sendReport(
                        host,
                        HidReportDescriptor.REPORT_ID_CONSUMER,
                        HidReportDescriptor.encodeConsumerReport(consumerUsage)
                    )
                    delay(45)
                    hid.sendReport(
                        host,
                        HidReportDescriptor.REPORT_ID_CONSUMER,
                        HidReportDescriptor.encodeConsumerReport(0)
                    )
                } else if (keyboardUsage != null) {
                    hid.sendReport(
                        host,
                        HidReportDescriptor.REPORT_ID_KEYBOARD,
                        HidReportDescriptor.encodeKeyboardReport(keyboardUsage)
                    )
                    delay(45)
                    hid.sendReport(
                        host,
                        HidReportDescriptor.REPORT_ID_KEYBOARD,
                        HidReportDescriptor.encodeKeyboardReport(0)
                    )
                }
            } catch (_: SecurityException) {
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun sendMouseReport(buttonsMask: Int, dx: Int, dy: Int, wheel: Int = 0) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedBtDevice ?: return
        val hid = hidDevice ?: return
        if (!hasConnectPermission()) return
        try {
            hid.sendReport(
                host,
                HidReportDescriptor.REPORT_ID_MOUSE,
                HidReportDescriptor.encodeMouseReport(buttonsMask, dx, dy, wheel)
            )
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun sendMouseClick(buttonMask: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedBtDevice ?: return
        val hid = hidDevice ?: return
        if (!hasConnectPermission()) return
        scope.launch {
            try {
                hid.sendReport(
                    host,
                    HidReportDescriptor.REPORT_ID_MOUSE,
                    HidReportDescriptor.encodeMouseReport(buttonMask, 0, 0, 0)
                )
                delay(40)
                hid.sendReport(
                    host,
                    HidReportDescriptor.REPORT_ID_MOUSE,
                    HidReportDescriptor.encodeMouseReport(0, 0, 0, 0)
                )
            } catch (_: SecurityException) {
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun sendKeyboardState(modifierMask: Int, keyCodes: Collection<Int>) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedBtDevice ?: return
        val hid = hidDevice ?: return
        if (!hasConnectPermission()) return
        try {
            hid.sendReport(
                host,
                HidReportDescriptor.REPORT_ID_KEYBOARD,
                HidReportDescriptor.encodeKeyboardStateReport(modifierMask, keyCodes)
            )
        } catch (_: SecurityException) {
        }
    }

    @SuppressLint("MissingPermission")
    fun sendKeyboardTap(hidKeyCode: Int, modifierMask: Int = 0) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val host = connectedBtDevice ?: return
        val hid = hidDevice ?: return
        if (!hasConnectPermission()) return
        scope.launch {
            try {
                hid.sendReport(
                    host,
                    HidReportDescriptor.REPORT_ID_KEYBOARD,
                    HidReportDescriptor.encodeKeyboardReport(hidKeyCode, modifierMask)
                )
                delay(40)
                hid.sendReport(
                    host,
                    HidReportDescriptor.REPORT_ID_KEYBOARD,
                    HidReportDescriptor.encodeKeyboardReport(0, 0)
                )
            } catch (_: SecurityException) {
            }
        }
    }

    fun release() {
        stopScan()
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && hasConnectPermission()) {
            try {
                hidDevice?.unregisterApp()
                bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hidDevice)
            } catch (_: SecurityException) {
            }
        }
        executor.shutdown()
    }

    private fun hasRequiredPermissions(): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    private fun hasConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun hasScanPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        }
    }

    @SuppressLint("MissingPermission")
    private fun safeMapDevice(device: BluetoothDevice): TvBluetoothDevice? {
        return if (hasConnectPermission()) mapDevice(device, null) else null
    }

    @SuppressLint("MissingPermission")
    private fun mapDevice(device: BluetoothDevice, rssi: Int?): TvBluetoothDevice {
        val rawName = try {
            device.name?.takeIf { it.isNotBlank() }
        } catch (_: SecurityException) {
            null
        } ?: "Dispositivo (${device.address.takeLast(5)})"

        val deviceClass = try {
            device.bluetoothClass?.deviceClass
        } catch (_: SecurityException) {
            null
        }
        val majorClass = try {
            device.bluetoothClass?.majorDeviceClass
        } catch (_: SecurityException) {
            null
        }

        val lower = rawName.lowercase()
        val category = when {
            lower.contains("tv") || lower.contains("bravia") || lower.contains("samsung") ||
                lower.contains("lg") || lower.contains("tcl") || lower.contains("hisense") ||
                lower.contains("chromecast") || lower.contains("shield") || lower.contains("xiaomi") ||
                lower.contains("mi box") || lower.contains("fire") ||
                deviceClass == BluetoothClass.Device.AUDIO_VIDEO_VIDEO_DISPLAY_AND_LOUDSPEAKER ||
                deviceClass == BluetoothClass.Device.AUDIO_VIDEO_SET_TOP_BOX -> DeviceCategory.TV
            majorClass == BluetoothClass.Device.Major.AUDIO_VIDEO -> DeviceCategory.AUDIO_VIDEO
            majorClass == BluetoothClass.Device.Major.COMPUTER -> DeviceCategory.COMPUTER
            else -> DeviceCategory.OTHER
        }

        val bonded = try {
            device.bondState == BluetoothDevice.BOND_BONDED
        } catch (_: SecurityException) {
            false
        }

        return TvBluetoothDevice(
            name = rawName,
            address = device.address,
            isBonded = bonded,
            category = category,
            rssi = rssi
        )
    }

    private fun TvBluetoothDevice.categoryPriority(): Int = when (category) {
        DeviceCategory.TV -> 0
        DeviceCategory.AUDIO_VIDEO -> 1
        DeviceCategory.COMPUTER -> 2
        DeviceCategory.OTHER -> 3
    }

    @Suppress("DEPRECATION")
    private fun getParcelableDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }
}
