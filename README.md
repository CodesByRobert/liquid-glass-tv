# Liquid Glass TV

Launcher alternativo para Android TV (Kotlin + Jetpack Compose) y salvapantallas nativo mediante DreamService.

## Seguridad y comportamiento

- No modifica, deshabilita ni desinstala el launcher original del fabricante.
- No cambia el launcher predeterminado durante la instalación. El usuario lo elige desde Ajustes.
- Si se selecciona Liquid Glass TV como inicio, el launcher de fábrica sigue instalado y puede volver a elegirse en Ajustes del sistema.
- No requiere ADB para el uso normal ni para seleccionar las opciones desde los menús del televisor.
- La app consulta actividades de launcher instaladas para mostrar aplicaciones compatibles con Android TV.

## Compilar en GitHub Actions

El workflow está incluido en esta rama. Primero debe integrarse el PR en `main` para que GitHub Actions lo reconozca como workflow del repositorio. Después de integrarlo, cada push a `main` o a las ramas `feature/**` ejecutará la compilación. Al finalizar, abre **Actions → Android TV APK → Artifacts** y descarga `liquid-glass-tv-debug-apk`. Dentro encontrarás `app-debug.apk`.

También puedes ejecutar el workflow manualmente desde Actions una vez integrado en `main`.

## Instalar en el televisor

1. Descarga el APK desde el artefacto de GitHub Actions usando el navegador del televisor o una memoria USB.
2. Autoriza la instalación desde esa fuente si Android TV lo solicita.
3. Instala **Liquid Glass TV**. No desinstales el launcher original.
4. Abre la aplicación y entra en **Ajustes**.
5. Selecciona **Usar como pantalla de inicio** y elige Liquid Glass TV.
6. En Ajustes → Salvapantallas, elige **Liquid Dreams — Galería** y ajusta el tiempo de espera.

La primera carga de cada pintura requiere conexión a Internet. Las imágenes se descargan desde Wikimedia Commons en alta resolución y se guardan en la caché privada de la app. La disponibilidad y el nombre de archivo pueden cambiar en el origen; si una obra no carga, revisa la conexión o consulta el enlace del catálogo en `PaintingCatalog.kt`.

## Respaldo ADB (solo si el firmware oculta los menús)

No es necesario para la activación normal. Si el fabricante oculta los menús y dispones de ADB, estos comandos son una alternativa avanzada. No desinstalan ni deshabilitan el launcher de fábrica.

```bash
adb shell cmd package set-home-activity tv.liquidglass.launcher/.MainActivity
adb shell settings put secure screensaver_components tv.liquidglass.launcher/.dream.LiquidDreamService
```

Los comandos ADB pueden variar según el firmware. Úsalos únicamente como respaldo y no ejecutes comandos de desinstalación o deshabilitación de paquetes del sistema.

## Compatibilidad y notas

- minSdk 26; compileSdk/targetSdk 35. Diseñado para Android TV moderno.
- El fabricante puede personalizar u ocultar las pantallas `ACTION_HOME_SETTINGS` y `ACTION_DREAM_SETTINGS`. En ese caso el botón muestra un aviso y se puede revisar el menú de pantalla de inicio/salvapantallas del sistema.
- El catálogo de aplicaciones se basa en las actividades `LEANBACK_LAUNCHER` y `LAUNCHER` visibles para Android.
- Las pinturas son obras de dominio público servidas por Wikimedia Commons; la aplicación necesita Internet para descargarlas por primera vez.
