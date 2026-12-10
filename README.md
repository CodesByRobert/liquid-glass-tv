# Glass TV — Android TV 14

Aplicación launcher y salvapantallas para Android TV. Identificador: `com.glasstv.launcher`.

## Componentes Android

- Launcher: `com.glasstv.launcher/.MainActivity`.
- Salvapantallas: `com.glasstv.launcher/.GlassDreamService`.
- El Manifest declara HOME y DEFAULT en MainActivity y registra GlassDreamService con `BIND_DREAM_SERVICE`.
- AGP 8.5.2, Kotlin 2.0.20, Java 17, Gradle 8.9, compileSdk/targetSdk 34 (Android 14).

## Compilación automática en GitHub Actions

El workflow `.github/workflows/build.yml`:

1. Instala Java 17.
2. Instala `platforms;android-34` y `build-tools;34.0.0` con `sdkmanager`.
3. Usa Gradle 8.9 instalado en el runner; no depende de `gradlew` ni de un wrapper local.
4. Si el proyecto no está descomprimido en el repositorio, extrae `project.zip` en la raíz.
5. Descarga las obras y ejecuta `gradle :app:assembleRelease`.
6. Publica `GlassTV.apk` en Actions Artifacts y crea un GitHub Release automático.

Para descargarlo, abre **Actions → última ejecución → Artifacts**, o la sección **Releases** del repositorio.

## Activación normal en el televisor

Instala GlassTV.apk y selecciónalo desde los ajustes del televisor como aplicación de inicio (HOME) y como salvapantallas. Los nombres de los menús pueden variar según el firmware.

## Comandos ADB de respaldo — Android TV 14

Úsalos solo si el firmware no muestra los selectores habituales. Ejecuta cada comando desde un ordenador con ADB conectado al televisor:

```bash
adb shell cmd role add-role-holder --user 0 android.app.role.HOME com.glasstv.launcher
adb shell cmd package set-home-activity com.glasstv.launcher/com.glasstv.launcher.MainActivity
adb shell settings put secure screensaver_components com.glasstv.launcher/com.glasstv.launcher.GlassDreamService
```

Los dos primeros comandos son métodos alternativos para establecer HOME. No desinstales ni deshabilites el launcher de fábrica; conservarlo permite volver al inicio original si algo falla.

## Estado de validación

La configuración de Gradle y los componentes del Manifest se revisaron estáticamente. La compilación real de Actions y la prueba física en el Olimpo 40DCOL deben confirmarse con la primera ejecución.
