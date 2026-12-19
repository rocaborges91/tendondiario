# Tendón Diario

App Android simple: lista de ejercicios del día, racha de días seguidos,
recordatorio diario y widget de pantalla de inicio.

## Generar el APK con GitHub (sin instalar nada)
1. Crea una cuenta gratis en https://github.com y un repositorio nuevo.
2. Sube TODO el contenido de esta carpeta (incluida la carpeta .github).
3. Entra a la pestaña "Actions" y espera a que termine "Build APK" (3-6 minutos).
4. Abre esa ejecución, baja hasta "Artifacts" y descarga TendonDiario-apk.
5. Descomprime el .zip: dentro está app-debug.apk. Arrástralo a BlueStacks.

## Para modificar los ejercicios
Edita la lista `exercises` en app/src/main/java/com/tendondiario/app/MainActivity.kt
