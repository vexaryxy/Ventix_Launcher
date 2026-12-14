# VENTIX Launcher

Launcher nativo para **Minecraft Bedrock Edition** en Android, desarrollado en **Kotlin + Jetpack Compose + Media3 ExoPlayer** por **© Veyrion**.

## Características implementadas

- **Orientación horizontal obligatoria (`sensorLandscape`)** con modo inmersivo y soporte para recortes de pantalla (notch/punch-hole).
- **Vídeo de fondo MP4 con Android Media3 ExoPlayer**:
  - Reproducción automática en bucle continuo (`REPEAT_MODE_ONE`), sin controles visibles ni bloqueo táctil, manteniendo la proporción (`RESIZE_MODE_ZOOM`).
  - Fondo animado alternativo automático si el vídeo se desactiva o falla al cargar.
  - Posibilidad de seleccionar otro vídeo `.mp4` desde **Ajustes** con permisos persistentes (`OpenDocument`) o restaurar el vídeo integrado (`res/raw/ventix_bg.mp4`).
- **Detección e integración real con Minecraft Bedrock (`com.mojang.minecraftpe`)**:
  - Verificación de instalación, versión y capacidad de inicio mediante `PackageManager`.
  - Aviso automático si no está instalado con acceso a Google Play Store.
  - Botón principal **«JUGAR»** para iniciar la instalación original de Minecraft.
  - Importación nativa de archivos `.mcworld`, `.mcpack` y `.mcaddon` directamente a Minecraft.
  - Gestión de **Servidores** con envío mediante `minecraft://?addExternalServer=...` o `minecraft://connect/...`.
  - Gestión de **Mundos**, temas, colores personalizados, contraste y preferencias persistidas con **Jetpack DataStore**.

## Limitaciones técnicas de Android / Minecraft Bedrock

- **Lectura y apertura directa de mundos locales**: Desde Android 11+ (*Scoped Storage*), Android restringe el acceso de aplicaciones externas a `/Android/data/com.mojang.minecraftpe/`, y Minecraft Bedrock no expone un esquema URI público para abrir un mundo guardado específico directamente. Por ello, la sección **Mundos** organiza accesos rápidos personalizados, notas/semillas e importa archivos `.mcworld` directamente hacia Minecraft.

## Compilación y firma estable (APK)

### En GitHub Actions
El flujo `.github/workflows/android-build.yml` compila automáticamente:
- `VENTIX-Launcher-debug-apk` en cada push/PR.
- `VENTIX-Launcher-release-apk` firmado de forma estable si configuras estos 4 secretos en **Settings → Secrets and variables → Actions**:

1. Genera tu keystore una única vez:
   ```bash
   keytool -genkeypair -v -keystore ventix-release.keystore -alias ventix -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convierte el keystore a Base64:
   ```bash
   base64 -w 0 ventix-release.keystore
   ```
3. Crea los secretos en GitHub:
   - `VENTIX_KEYSTORE_BASE64`
   - `VENTIX_KEYSTORE_PASSWORD`
   - `VENTIX_KEY_ALIAS` (`ventix`)
   - `VENTIX_KEY_PASSWORD`

Mantener ese mismo keystore garantiza que todas las futuras actualizaciones del APK se instalen encima sin perder datos.

### En Android Studio / local
Abre la carpeta raíz en **Android Studio** (JDK 17, Android SDK 35) o compila con Gradle 8.11.1:
```bash
gradle assembleDebug
```
Para firmar una release local, crea `keystore.properties` en la raíz (ignorado por Git):
```properties
storeFile=ventix-release.keystore
storePassword=TU_PASSWORD
keyAlias=ventix
keyPassword=TU_PASSWORD
```
Luego ejecuta:
```bash
gradle assembleRelease
```