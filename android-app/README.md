# NEXAR HID Bridge

Proyecto Android nativo en Kotlin, Jetpack Compose y Material 3 para detectar
mandos físicos y validar su mapeado a un estado de control tipo Nintendo Switch.

## Estado de la versión 1

- Detecta gamepads reales mediante `Android InputDevice API`.
- Lee botones con `KeyEvent` y sticks/gatillos con `MotionEvent`.
- Actualiza la lista cuando un dispositivo se conecta o desconecta.
- Identifica Bluetooth, USB OTG y los datos disponibles de VID/PID.
- Incluye flujo de solicitud de permiso para dispositivos USB.
- Mapea Xbox A/B/X/Y, bumpers, gatillos, sticks, View y Menu.
- Guarda perfiles personalizados en `DataStore Preferences`.
- Incluye calibración automática basada en la posición real actual.
- Muestra diagnóstico de Bluetooth, Bluetooth HID, USB Host y Gamepad API.
- Prepara `BluetoothHidManager`, `HidReport` y `SwitchControllerState`.

La aplicación **no finge** una conexión con Nintendo Switch. El motor de salida
es únicamente interno y de prueba hasta que se implemente una ruta HID
compatible con el dispositivo Android objetivo.

## Abrir y compilar

1. Abre la carpeta `android-app` en Android Studio actualizado.
2. Permite que Android Studio descargue el Gradle wrapper y las dependencias.
3. Usa un dispositivo o emulador con Android 8.0 (API 26) o superior.
4. Para probar entrada real, conecta un mando Bluetooth o USB OTG al dispositivo.
5. Ejecuta `app` y concede solo el permiso Bluetooth moderno cuando Android lo solicite;
   el permiso USB se solicita únicamente al detectar un dispositivo USB compatible.

Desde un entorno con Android SDK instalado:

```bash
./gradlew assembleDebug
./gradlew test
```

La compilación local de este entorno de desarrollo requiere Android SDK y
`sdkmanager`; el proyecto está preparado para la compilación estándar de Android
Studio y no depende de una aplicación web.