package com.nexar.hidbridge.ui

import android.content.Context
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nexar.hidbridge.calibration.CalibrationManager
import com.nexar.hidbridge.calibration.CalibrationSettings
import com.nexar.hidbridge.diagnostics.DiagnosticItem
import com.nexar.hidbridge.diagnostics.DiagnosticManager
import com.nexar.hidbridge.hid.BluetoothHidManager
import com.nexar.hidbridge.input.ControllerInfo
import com.nexar.hidbridge.input.ControllerInputState
import com.nexar.hidbridge.input.ControllerManager
import com.nexar.hidbridge.input.InputEventProcessor
import com.nexar.hidbridge.input.UsbControllerInfo
import com.nexar.hidbridge.input.UsbControllerManager
import com.nexar.hidbridge.mapping.ControllerProfile
import com.nexar.hidbridge.mapping.MappingEngine
import com.nexar.hidbridge.mapping.MappingRepository
import com.nexar.hidbridge.switching.SwitchControllerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class NexarScreen(val label: String) {
    HOME("Inicio"),
    CONTROLLER("Controlador"),
    MAPPING("Mapeo"),
    PROFILES("Perfiles"),
    DIAGNOSTICS("Diagnóstico"),
    SETTINGS("Ajustes"),
}

data class NexarUiState(
    val screen: NexarScreen = NexarScreen.HOME,
    val controllers: List<ControllerInfo> = emptyList(),
    val usbControllers: List<UsbControllerInfo> = emptyList(),
    val input: ControllerInputState = ControllerInputState(),
    val switchState: SwitchControllerState = SwitchControllerState(),
    val profiles: List<ControllerProfile> = listOf(ControllerProfile.default()),
    val activeProfile: ControllerProfile = ControllerProfile.default(),
    val calibration: CalibrationSettings = CalibrationSettings(),
    val diagnostics: List<DiagnosticItem> = emptyList(),
    val logs: List<String> = listOf("[--:--:--] Esperando eventos del controlador"),
    val hidStatus: String = "Bluetooth HID Device no disponible en este dispositivo Android.",
    val toast: String? = null,
)

class NexarViewModel(
    private val controllerManager: ControllerManager,
    private val repository: MappingRepository,
    private val mappingEngine: MappingEngine,
    private val calibrationManager: CalibrationManager,
    private val diagnosticManager: DiagnosticManager,
    private val hidManager: BluetoothHidManager,
    private val usbControllerManager: UsbControllerManager,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        NexarUiState(
            diagnostics = diagnosticManager.snapshot(),
            hidStatus = hidManager.statusMessage,
            usbControllers = usbControllerManager.controllers(),
        ),
    )
    val uiState: StateFlow<NexarUiState> = _uiState.asStateFlow()
    private val inputProcessor = InputEventProcessor(::onInput)

    init {
        viewModelScope.launch {
            combine(controllerManager.controllers, repository.profiles, repository.activeProfileId) {
                    controllers, profiles, activeId ->
                val active = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
                Triple(controllers, profiles, active)
            }.collect { (controllers, profiles, active) ->
                _uiState.update {
                    it.copy(
                        controllers = controllers,
                        profiles = profiles,
                        activeProfile = active,
                        calibration = active.toCalibrationSettings(),
                    )
                }
            }
        }
        viewModelScope.launch {
            usbControllerManager.controllerState.collect { devices ->
                _uiState.update { it.copy(usbControllers = devices) }
            }
        }
    }

    fun navigate(screen: NexarScreen) = _uiState.update { it.copy(screen = screen, toast = null) }

    fun handleKeyEvent(event: KeyEvent) {
        inputProcessor.processKeyEvent(event)
    }

    fun handleMotionEvent(event: MotionEvent) {
        inputProcessor.processMotionEvent(event)
    }

    fun requestUsbPermission(deviceIndex: Int) {
        val device = usbControllerManager.devices().getOrNull(deviceIndex) ?: return
        usbControllerManager.requestPermission(device) { granted ->
            _uiState.update {
                it.copy(
                    usbControllers = usbControllerManager.controllers(),
                    toast = if (granted) "Permiso USB concedido" else "Permiso USB rechazado.",
                )
            }
        }
    }

    fun selectProfile(profile: ControllerProfile) {
        viewModelScope.launch { repository.selectProfile(profile.id) }
    }

    fun saveMapping(profile: ControllerProfile) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            notify("Perfil guardado localmente")
        }
    }

    fun restoreMapping() {
        saveMapping(ControllerProfile.default())
    }

    fun createProfile(name: String) {
        val base = _uiState.value.activeProfile
        val profile = base.copy(
            id = "custom-${System.currentTimeMillis()}",
            name = name.trim().ifBlank { "Personalizado" },
        )
        saveMapping(profile)
    }

    fun deleteProfile(profile: ControllerProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile.id)
            notify("Perfil eliminado")
        }
    }

    fun calibrate() {
        val nextCalibration = calibrationManager.automaticallyCalibrate(
            _uiState.value.input,
            _uiState.value.calibration,
        )
        _uiState.update {
            it.copy(calibration = nextCalibration, toast = "Calibración automática completada con la posición actual")
        }
        persistCalibration(nextCalibration)
    }

    fun updateCalibration(settings: CalibrationSettings) {
        _uiState.update {
            it.copy(
                calibration = settings,
                activeProfile = it.activeProfile.copy(
                    deadzone = settings.deadzone,
                    sensitivity = settings.sensitivity,
                    invertX = settings.invertX,
                    invertY = settings.invertY,
                    leftCenterX = settings.leftCenterX,
                    leftCenterY = settings.leftCenterY,
                    rightCenterX = settings.rightCenterX,
                    rightCenterY = settings.rightCenterY,
                    maximum = settings.maximum,
                    leftTriggerMinimum = settings.leftTriggerMinimum,
                    rightTriggerMinimum = settings.rightTriggerMinimum,
                ),
            )
        }
        persistCalibration(settings)
    }

    fun clearLog() = _uiState.update {
        it.copy(logs = listOf("[--:--:--] Consola limpia"))
    }

    private fun onInput(input: ControllerInputState, event: String?) {
        val mapped = mappingEngine.map(input, _uiState.value.activeProfile)
        _uiState.update {
            it.copy(
                input = input,
                switchState = mapped,
                logs = event?.let { message ->
                    (it.logs + "[${timestamp()}] $message").takeLast(80)
                } ?: it.logs,
            )
        }
    }

    private fun notify(message: String) {
        _uiState.update { it.copy(toast = message) }
    }

    private fun persistCalibration(settings: CalibrationSettings) {
        val current = _uiState.value.activeProfile
        viewModelScope.launch {
            repository.saveProfile(
                current.copy(
                    deadzone = settings.deadzone,
                    sensitivity = settings.sensitivity,
                    invertX = settings.invertX,
                    invertY = settings.invertY,
                    leftCenterX = settings.leftCenterX,
                    leftCenterY = settings.leftCenterY,
                    rightCenterX = settings.rightCenterX,
                    rightCenterY = settings.rightCenterY,
                    maximum = settings.maximum,
                    leftTriggerMinimum = settings.leftTriggerMinimum,
                    rightTriggerMinimum = settings.rightTriggerMinimum,
                ),
            )
        }
    }
    private fun timestamp() = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())

    override fun onCleared() {
        controllerManager.close()
        usbControllerManager.close()
        hidManager.release()
        super.onCleared()
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    NexarViewModel(
                        controllerManager = ControllerManager(context),
                        repository = MappingRepository(context),
                        mappingEngine = MappingEngine(),
                        calibrationManager = CalibrationManager(),
                        diagnosticManager = DiagnosticManager(context),
                        hidManager = BluetoothHidManager(context),
                        usbControllerManager = UsbControllerManager(context),
                    ) as T
            }
    }
}

private fun ControllerProfile.toCalibrationSettings() = CalibrationSettings(
    leftCenterX = leftCenterX,
    leftCenterY = leftCenterY,
    rightCenterX = rightCenterX,
    rightCenterY = rightCenterY,
    deadzone = deadzone,
    maximum = maximum,
    sensitivity = sensitivity,
    invertX = invertX,
    invertY = invertY,
    leftTriggerMinimum = leftTriggerMinimum,
    rightTriggerMinimum = rightTriggerMinimum,
)