# Tendón Diario (v2.0)

App Android: rutinas por zona del cuerpo, temporizadores de ejercicios,
racha de días seguidos, calendario, logros, recordatorio diario y widget.

## Generar el APK con GitHub
1. Sube TODO el contenido de esta carpeta (incluido app/debug.keystore) a tu repositorio.
2. Pestaña "Actions": espera a que termine "Build APK".
3. Descarga el artefacto TendonDiario-apk y descomprímelo: dentro está app-debug.apk.

## Editar ejercicios
Archivo: app/src/main/java/com/tendondiario/app/Routines.kt
(workSec = 0 significa ejercicio por repeticiones, sin temporizador)
