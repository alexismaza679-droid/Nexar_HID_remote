package com.nexar.hidbridge.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexar.hidbridge.calibration.CalibrationSettings
import com.nexar.hidbridge.input.ControllerInfo
import com.nexar.hidbridge.input.ControllerInputState
import com.nexar.hidbridge.input.UsbControllerInfo
import com.nexar.hidbridge.mapping.ControllerProfile
import com.nexar.hidbridge.switching.SwitchControllerState

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun NexarApp(
    state: NexarUiState,
    onNavigate: (NexarScreen) -> Unit,
    onKeyEvent: (android.view.KeyEvent) -> Unit,
    onMotionEvent: (android.view.MotionEvent) -> Unit,
    onRequestUsbPermission: (Int) -> Unit,
    onSelectProfile: (ControllerProfile) -> Unit,
    onSaveMapping: (ControllerProfile) -> Unit,
    onRestoreMapping: () -> Unit,
    onCreateProfile: (String) -> Unit,
    onDeleteProfile: (ControllerProfile) -> Unit,
    onCalibrate: () -> Unit,
    onUpdateCalibration: (CalibrationSettings) -> Unit,
    onClearLog: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.toast) {
        state.toast?.let { snackbar.showSnackbar(it) }
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .onKeyEvent { false },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0D1219)) {
                NexarScreen.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = state.screen == destination,
                        onClick = { onNavigate(destination) },
                        icon = { Text(destination.label.take(1), fontWeight = FontWeight.Bold) },
                        label = { Text(destination.label, maxLines = 1, fontSize = 10.sp) },
                    )
                }
            }
        },
        containerColor = Color(0xFF080B10),
    ) { padding ->
        AnimatedContent(
            targetState = state.screen,
            label = "screen",
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) { screen ->
            when (screen) {
                NexarScreen.HOME -> HomeScreen(state, onNavigate)
                NexarScreen.CONTROLLER -> ControllerScreen(state, onNavigate, onRequestUsbPermission)
                NexarScreen.MAPPING -> MappingScreen(state, onSaveMapping, onRestoreMapping)
                NexarScreen.PROFILES -> ProfilesScreen(
                    state,
                    onSelectProfile,
                    onCreateProfile,
                    onDeleteProfile,
                    onCalibrate,
                    onUpdateCalibration,
                )
                NexarScreen.DIAGNOSTICS -> DiagnosticsScreen(state, onClearLog)
                NexarScreen.SETTINGS -> SettingsScreen(state)
            }
        }
    }
}

@Composable
private fun ScreenColumn(content: @Composable () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) { item { content() } }
}

@Composable
private fun Header(eyebrow: String, title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(eyebrow.uppercase(), color = Color(0xFF58D6BE), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text(title, fontSize = 29.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE7EEF2))
        subtitle?.let { Text(it, color = Color(0xFFABB9C2), fontSize = 14.sp) }
    }
}

@Composable
private fun HomeScreen(state: NexarUiState, onNavigate: (NexarScreen) -> Unit) {
    ScreenColumn {
        Header(
            eyebrow = "NEXAR / HID BRIDGE",
            title = "Universal controller bridge",
            subtitle = "Entrada real de Android, mapeado transparente y pruebas sin prometer una conexión que todavía no existe.",
        )
        Spacer(Modifier.height(8.dp))
        StatusCard(
            eyebrow = "ENTRADA",
            title = state.controllers.firstOrNull()?.name ?: "Sin controlador",
            status = if (state.controllers.isNotEmpty()) "CONECTADO" else "DESCONECTADO",
            detail = state.controllers.firstOrNull()?.connection?.label ?: "Conecta un mando Bluetooth o USB OTG",
            accent = state.controllers.isNotEmpty(),
        )
        StatusCard(
            eyebrow = "SALIDA",
            title = "Switch Controller Engine",
            status = "LISTO PARA PRUEBA",
            detail = "Motor interno de validación",
            accent = true,
        )
        WarningCard("Límite actual", "NEXAR todavía no afirma conexión con Nintendo Switch. Bluetooth HID Device se reporta según las capacidades reales del dispositivo.")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionButton("Probar controles", "Lee botones, sticks y gatillos en tiempo real") { onNavigate(NexarScreen.CONTROLLER) }
            ActionButton("Editar mapeo", "Xbox A → Switch B y asignaciones personalizadas") { onNavigate(NexarScreen.MAPPING) }
            ActionButton("Perfiles y calibración", "Guarda configuraciones localmente") { onNavigate(NexarScreen.PROFILES) }
            ActionButton("Diagnóstico", "Comprueba APIs y capacidades del dispositivo") { onNavigate(NexarScreen.DIAGNOSTICS) }
            ActionButton("Ajustes", "Estado HID, permisos y versión del puente") { onNavigate(NexarScreen.SETTINGS) }
        }
    }
}

@Composable
private fun StatusCard(eyebrow: String, title: String, status: String, detail: String, accent: Boolean) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(10.dp).clip(CircleShape).background(if (accent) Color(0xFF58D6BE) else Color(0xFF62717A)),
            )
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(eyebrow, fontSize = 11.sp, color = Color(0xFF8C9AA3), fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(detail, fontSize = 13.sp, color = Color(0xFFABB9C2))
            }
            Text(status, fontSize = 10.sp, color = if (accent) Color(0xFF58D6BE) else Color(0xFF9AA8B0), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WarningCard(title: String, body: String) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2115)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Color(0xFFF4C77E), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(body, color = Color(0xFFD8C8AD), fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun ActionButton(title: String, subtitle: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE7EEF2)),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFF9AA8B0), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ControllerScreen(
    state: NexarUiState,
    onNavigate: (NexarScreen) -> Unit,
    onRequestUsbPermission: (Int) -> Unit,
) {
    ScreenColumn {
        Header("CONTROLADOR / TEST", "Controller Test", "Los valores se actualizan con eventos físicos de Android Input System.")
        if (state.controllers.isEmpty()) {
            WarningCard("Sin entrada", "Conecta un mando compatible por Bluetooth o USB OTG. Esta pantalla no genera datos falsos.")
        } else {
            ControllerIdentity(state.controllers.first())
        }
        UsbControllers(state.usbControllers, onRequestUsbPermission)
        InputMonitor(state.input)
        ButtonMonitor(state.input)
        Text("Salida mapeada", color = Color(0xFF58D6BE), fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp)
        SwitchOutput(state.switchState)
        DeveloperConsole(state.logs, onNavigate)
    }
}

@Composable
private fun ControllerIdentity(controller: ControllerInfo) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(controller.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${controller.connection.label}  •  ${controller.buttonCount} botones  •  ${controller.axisCount} ejes", color = Color(0xFF58D6BE), fontSize = 13.sp)
            Text("VID ${controller.vendorId.toString(16).uppercase()}  /  PID ${controller.productId.toString(16).uppercase()}", color = Color(0xFFABB9C2), fontSize = 12.sp)
            Text("Descriptor: ${controller.descriptor.ifBlank { "No disponible" }}", color = Color(0xFF7F8D96), fontSize = 11.sp, maxLines = 2)
        }
    }
}

@Composable
private fun UsbControllers(
    devices: List<UsbControllerInfo>,
    onRequestPermission: (Int) -> Unit,
) {
    if (devices.isEmpty()) return
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "USB OTG DEVICES",
                color = Color(0xFF8C9AA3),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.3.sp,
            )
            devices.forEachIndexed { index, device ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(device.name, fontWeight = FontWeight.SemiBold)
                        Text(
                            "VID ${device.vendorId.toString(16).uppercase()} / PID ${device.productId.toString(16).uppercase()}  •  ${device.interfaces} interfaces",
                            color = Color(0xFFABB9C2),
                            fontSize = 11.sp,
                        )
                    }
                    if (device.permissionGranted) {
                        Text("PERMITIDO", color = Color(0xFF58D6BE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    } else {
                        TextButton(onClick = { onRequestPermission(index) }) {
                            Text("Permitir")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InputMonitor(input: ControllerInputState) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        AxisCard("LEFT STICK", input.leftX, input.leftY, Modifier.weight(1f))
        AxisCard("RIGHT STICK", input.rightX, input.rightY, Modifier.weight(1f))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        TriggerCard("LT", input.leftTrigger, Modifier.weight(1f))
        TriggerCard("RT", input.rightTrigger, Modifier.weight(1f))
    }
}

@Composable
private fun AxisCard(label: String, x: Float, y: Float, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("X  ${formatAxis(x)}", fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            Text("Y  ${formatAxis(y)}", fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        }
    }
}

@Composable
private fun TriggerCard(label: String, value: Float, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, color = Color(0xFF8C9AA3), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text("${(value * 100).toInt()}%", color = Color(0xFF58D6BE), fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator({ value }, Modifier.fillMaxWidth(), color = Color(0xFF58D6BE), trackColor = Color(0xFF2A3841))
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ButtonMonitor(input: ControllerInputState) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("BUTTON MONITOR", color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("A", "B", "X", "Y", "LB", "RB", "LT", "RT", "LS", "RS", "D-Pad", "View", "Menu").forEach { button ->
                    val active = button in input.pressedButtons
                    Text(
                        button,
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) Color(0xFF58D6BE) else Color(0xFF1A232E))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        color = if (active) Color(0xFF00201B) else Color(0xFFC3CED3),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchOutput(output: SwitchControllerState) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101B1A)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(output.pressedButtons.ifEmpty { setOf("Sin botones pulsados") }.joinToString("  "), color = Color(0xFF58D6BE), fontWeight = FontWeight.Bold)
            Text("LS ${formatAxis(output.leftX)}, ${formatAxis(output.leftY)}    RS ${formatAxis(output.rightX)}, ${formatAxis(output.rightY)}", fontSize = 12.sp)
            Text("ZL ${(output.zl * 100).toInt()}%    ZR ${(output.zr * 100).toInt()}%", fontSize = 12.sp, color = Color(0xFFABB9C2))
        }
    }
}

@Composable
private fun DeveloperConsole(logs: List<String>, onNavigate: (NexarScreen) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("DEVELOPER CONSOLE", color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            TextButton(onClick = { onNavigate(NexarScreen.DIAGNOSTICS) }) { Text("Abrir diagnóstico") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1219)), shape = RoundedCornerShape(12.dp)) {
            Column(Modifier.padding(13.dp)) {
                logs.takeLast(6).forEach { Text(it, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, color = Color(0xFF9FB0B9), fontSize = 11.sp) }
            }
        }
    }
}

@Composable
private fun MappingScreen(state: NexarUiState, onSave: (ControllerProfile) -> Unit, onRestore: () -> Unit) {
    var mapping by remember(state.activeProfile.id, state.activeProfile.buttonMappings) { mutableStateOf(state.activeProfile.buttonMappings) }
    ScreenColumn {
        Header("MAPEO / ENGINE", "Mapping Editor", "Perfil activo: ${state.activeProfile.name}")
        Text("Cambia una salida y guarda el perfil. La conversión se aplica al motor interno de prueba.", color = Color(0xFFABB9C2), fontSize = 13.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Xbox button", color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("Switch output", color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Divider(Modifier.padding(vertical = 10.dp), color = Color(0xFF2A3841))
                mapping.entries.forEach { (input, output) ->
                    var value by remember(mapping, input) { mutableStateOf(output) }
                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(input, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(
                            value = value,
                            onValueChange = { value = it; mapping = mapping.toMutableMap().apply { put(input, it) } },
                            modifier = Modifier.width(150.dp),
                            singleLine = true,
                        )
                    }
                }
            }
        }
        Button(onClick = { onSave(state.activeProfile.copy(buttonMappings = mapping)) }, Modifier.fillMaxWidth()) { Text("Guardar perfil") }
        OutlinedButton(onClick = onRestore, Modifier.fillMaxWidth()) { Text("Restaurar predeterminado") }
    }
}

@Composable
private fun ProfilesScreen(
    state: NexarUiState,
    onSelect: (ControllerProfile) -> Unit,
    onCreate: (String) -> Unit,
    onDelete: (ControllerProfile) -> Unit,
    onCalibrate: () -> Unit,
    onUpdateCalibration: (CalibrationSettings) -> Unit,
) {
    var showCreate by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    ScreenColumn {
        Header("PERFILES / DATASTORE", "Profiles", "Guardados localmente en este dispositivo.")
        Button(onClick = { showCreate = true }, Modifier.fillMaxWidth()) { Text("Crear perfil") }
        state.profiles.forEach { profile ->
            val selected = profile.id == state.activeProfile.id
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onSelect(profile) },
                colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFF102A26) else Color(0xFF111720)),
                shape = RoundedCornerShape(16.dp),
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(profile.name, fontWeight = FontWeight.Bold)
                        Text("${profile.buttonMappings.size} asignaciones  •  deadzone ${(profile.deadzone * 100).toInt()}%", color = Color(0xFFABB9C2), fontSize = 12.sp)
                    }
                    if (selected) Text("ACTIVO", color = Color(0xFF58D6BE), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    if (profile.id != ControllerProfile.default().id) {
                        TextButton(onClick = { onDelete(profile) }) { Text("Eliminar") }
                    }
                }
            }
        }
        CalibrationCard(state.calibration, state.input, onCalibrate, onUpdateCalibration)
    }
    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Nuevo perfil") },
            text = { OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = { onCreate(name); showCreate = false; name = "" }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun CalibrationCard(
    settings: CalibrationSettings,
    input: ControllerInputState,
    onCalibrate: () -> Unit,
    onUpdateCalibration: (CalibrationSettings) -> Unit,
) {
    var deadzone by remember(settings.deadzone) { mutableStateOf(settings.deadzone.toString()) }
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("CALIBRACIÓN", color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Text("Centro actual  LS ${formatAxis(input.leftX)}, ${formatAxis(input.leftY)}  •  RS ${formatAxis(input.rightX)}, ${formatAxis(input.rightY)}", fontSize = 12.sp)
            OutlinedTextField(
                value = deadzone,
                onValueChange = {
                    deadzone = it
                    it.toFloatOrNull()?.coerceIn(0f, 0.5f)?.let { value ->
                        onUpdateCalibration(settings.copy(deadzone = value))
                    }
                },
                label = { Text("Deadzone") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = settings.sensitivity.toString(),
                onValueChange = { value ->
                    value.toFloatOrNull()?.coerceIn(0.1f, 3f)?.let {
                        onUpdateCalibration(settings.copy(sensitivity = it))
                    }
                },
                label = { Text("Sensibilidad (0.1 - 3.0)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = settings.maximum.toString(),
                onValueChange = { value ->
                    value.toFloatOrNull()?.coerceIn(0.1f, 1f)?.let {
                        onUpdateCalibration(settings.copy(maximum = it))
                    }
                },
                label = { Text("Máximo de eje") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = "${(settings.leftTriggerMinimum * 100).toInt()}%",
                onValueChange = { value ->
                    value.removeSuffix("%").toFloatOrNull()?.coerceIn(0f, 100f)?.let {
                        val minimum = it / 100f
                        onUpdateCalibration(
                            settings.copy(
                                leftTriggerMinimum = minimum,
                                rightTriggerMinimum = minimum,
                            ),
                        )
                    }
                },
                label = { Text("Umbral inicial de gatillos") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Invertir X", Modifier.weight(1f))
                Switch(
                    checked = settings.invertX,
                    onCheckedChange = { onUpdateCalibration(settings.copy(invertX = it)) },
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Invertir Y", Modifier.weight(1f))
                Switch(
                    checked = settings.invertY,
                    onCheckedChange = { onUpdateCalibration(settings.copy(invertY = it)) },
                )
            }
            Button(onClick = onCalibrate, Modifier.fillMaxWidth()) { Text("CALIBRAR AUTOMÁTICAMENTE") }
        }
    }
}

@Composable
private fun DiagnosticsScreen(state: NexarUiState, onClearLog: () -> Unit) {
    ScreenColumn {
        Header("NEXAR / DEVICE", "NEXAR Device Diagnostic", "Capacidades reportadas por el Android real.")
        state.diagnostics.forEach { item ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111720)).padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(if (item.available) Color(0xFF58D6BE) else Color(0xFFE07A7A)))
                Spacer(Modifier.width(12.dp))
                Text(item.label, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text(item.value, color = if (item.available) Color(0xFF58D6BE) else Color(0xFFE07A7A), fontSize = 12.sp)
            }
        }
        WarningCard("Bluetooth HID", state.hidStatus)
        Text("DEVELOPER CONSOLE", color = Color(0xFF8C9AA3), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1219)), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp)) {
                state.logs.forEach { Text(it, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF9FB0B9)) }
            }
        }
        OutlinedButton(onClick = onClearLog, Modifier.fillMaxWidth()) { Text("Limpiar log") }
    }
}

@Composable
private fun SettingsScreen(state: NexarUiState) {
    ScreenColumn {
        Header(
            "NEXAR / SETTINGS",
            "Ajustes",
            "Configuración local del puente y límites declarados por Android.",
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111720)),
            shape = RoundedCornerShape(16.dp),
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SettingRow("Versión", "1.0.0")
                SettingRow("Perfil activo", state.activeProfile.name)
                SettingRow("Controladores Android", state.controllers.size.toString())
                SettingRow("Dispositivos USB OTG", state.usbControllers.size.toString())
            }
        }
        WarningCard(
            "Límite de plataforma",
            state.hidStatus,
        )
        Text(
            "Permisos solicitados",
            color = Color(0xFF58D6BE),
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.2.sp,
        )
        Text(
            "NEXAR solicita únicamente Bluetooth moderno cuando Android lo requiere y permiso USB después de detectar un dispositivo compatible. No solicita contactos, SMS, cámara, micrófono ni archivos personales.",
            color = Color(0xFFABB9C2),
            fontSize = 13.sp,
            lineHeight = 19.sp,
        )
    }
}

@Composable
private fun SettingRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Color(0xFFABB9C2), fontSize = 13.sp)
        Text(value, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

private fun formatAxis(value: Float) = "%+.2f".format(Locale.US, value)