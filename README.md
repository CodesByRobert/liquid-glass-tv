# Glass TV — Android TV 14

Identificador del proyecto: `com.glasstv.launcher`.

## Componentes
- Launcher: `com.glasstv.launcher.MainActivity`.
- Salvapantallas: `com.glasstv.launcher.GlassDreamService`.
- El Manifest declara las categorías HOME y DEFAULT en MainActivity y registra GlassDreamService con BIND_DREAM_SERVICE.
- AGP 8.5.2, Kotlin 2.0.20, JDK 17, Gradle 8.9, compileSdk/targetSdk 34 (Android 14).

## Compilación
El workflow `.github/workflows/build.yml` instala JDK 17 y Android SDK 34, extrae `project.zip`, descarga las obras y compila `app-debug.apk`. El ZIP no trae Gradle Wrapper, por lo que Actions instala Gradle 8.9 y ejecuta `gradle :app:assembleDebug`.

Descarga el artefacto `GlassTV-AndroidTV14-debug` desde GitHub → Actions → última ejecución → Artifacts.

## Respaldo ADB
No se necesita ADB para la activación normal. Si el firmware oculta los menús de selección, estos son los comandos solicitados:

```bash
adb shell cmd role add-role-holder --user 0 android.app.role.HOME com.glasstv.launcher
adb shell cmd package set-home-activity com.glasstv.launcher/com.glasstv.launcher.MainActivity
adb shell settings put secure screensaver_components com.glasstv.launcher/com.glasstv.launcher.GlassDreamService
```

Los dos primeros son alternativas para fijar HOME según el comportamiento del firmware. No desinstales ni deshabilites el launcher original.

## Validación
La revisión estática confirma identificadores y configuración declarada. La compilación y la prueba física en el Olimpo 40DCOL aún deben verificarse en Actions y en el televisor.
