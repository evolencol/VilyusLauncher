# Vilyus Launcher

> **Descargar APK (Debug):** [VilyusLauncher-debug.apk](./VilyusLauncher-debug.apk) (también disponible en la carpeta *Vilyus Launcher* de Google Drive).

Launcher para Android (minSdk 33 / Android 13, targetSdk 36) con la interfaz **iOS 27.3.1 Liquid Glass**, calibrado para **Motorola Edge 60 Fusion** (`1220 × 2712`, 20:9, 120 Hz, cámara frontal centrada).

## Características incluidas

- **Tipografía oficial importada desde Google Drive:** Familia **SF Pro Display** (`res/font/sf_pro_display_*.otf`).
- **Liquid Glass (iOS 27):** Superficies con bordes especulares y slider **Ultraclear ↔ Tinted** en tiempo real desde *Personalizar* y *Ajustes*.
- **Pantalla de Inicio:**
  - Cuadrícula estilo iOS (4 columnas) con Dock flotante Liquid Glass.
  - Modo Edición (*jiggle*), quitar iconos/widgets, reordenar, administrar/ocultar páginas.
  - **Deshacer / Rehacer (Undo / Redo)** estilo iOS 27.
  - Estilos de icono: **Predeterminado**, **Oscuro**, **Cristal (Clear)** y **Teñido (Tinted)** con selector de tono/saturación, más **iconos grandes sin etiquetas**.
  - **Carpetas** con vista previa 3×3 y modal Liquid Glass con renombrado en línea.
- **Widgets (2×2, 4×2, 4×4 y Extra Grande 4×6):**
  - Reloj analógico en vivo, Clima (Open-Meteo en vivo), Baterías, Calendario (`CalendarContract`), Música (`MediaSession`), Fotos (`MediaStore`), Notas rápidas, Smart Stack y **soporte real para `AppWidgetHost` de Android**.
- **Vista Hoy** (deslizar a la derecha) y **Biblioteca de Apps** (deslizar a la izquierda) con categorías inteligentes y carpeta **Ocultas** protegida con biometría.
- **Spotlight Search** (deslizar hacia abajo): apps, contactos, **calculadora instantánea**, Play Store, búsqueda web y sugerencias.
- **Haptic Touch (pulsación larga):** atajos dinámicos de Android, ocultar app, bloqueo biométrico, nueva carpeta, compartir, info y desinstalar.
- **Centro de Control Liquid Glass** (deslizar desde arriba a la derecha o tocar iconos de estado): Wi-Fi, Datos, Bluetooth, Modo Avión, Linterna real, Brillo real (`WRITE_SETTINGS`), Volumen real, Rotación, No Molestar/Enfoque, Música, Apariencia, Captura y Bloqueo (`AccessibilityService`).
- **Dynamic Island:** Píldora interactiva dentro del launcher + **servicio de overlay flotante** sobre otras apps calibrado alrededor del recorte de cámara del Moto Edge 60 Fusion.
- **Pantalla de Bloqueo (Vista previa/overlay):** Reloj personalizable, fecha, clima, pila de notificaciones reales (`NotificationListenerService`), botones de Linterna y Cámara.
- **Bilingüe (ES / EN):** Cambio dinámico en *Ajustes → Idioma*.
- **Importador de Pack de Iconos (.ZIP):** En *Ajustes → Iconos e importador*, carga un `.ZIP` exportado de Figma (`<nombre_paquete>.png` o `<nombre_app>.png`) para sobrescribir cualquier icono automáticamente.
- **Asistente inicial de permisos:** Solicita rol de launcher predeterminado (`ROLE_HOME`), acceso a notificaciones, overlay, modificar ajustes, accesibilidad, No molestar y todos los permisos en tiempo de ejecución.

## Compilar APK Debug

```bash
./gradlew :app:assembleDebug
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.
