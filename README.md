# Radio Clásica

App Android para escuchar **Radio Clásica** (RNE R2) en streaming. Interfaz mínima con dos botones Play y Stop, reproducción en segundo plano y soporte para el Asistente de Google.

## Características

- **Reproducción en streaming** del canal RNE Radio Clásica (HLS).
- **Play / Stop** con interfaz simple en Jetpack Compose.
- **Reproducción en segundo plano**: sigue sonando al minimizar la app, apagar la pantalla o cambiar de app.
- **Resistente a rotación**: la reproducción no se corta al girar el dispositivo.
- **Notificación de medios** con controles de reproducción y título "Radio Clásica".
- **Órdenes de voz**: compatible con el Asistente de Google ("reproduce Radio Clásica", "para", "pausa").
- **Shortcuts** para abrir la app por voz ("Abrir Radio Clásica").

## Requisitos

- **Android 8.0 (API 26)** o superior.
- Conexión a internet.

## Detalles técnicos

### Stack

| Componente      | Tecnología |
|-----------------|------------|
| Lenguaje        | Kotlin 2.0 |
| UI              | Jetpack Compose (Material 3) |
| Reproducción    | AndroidX Media3 (ExoPlayer) |
| Formato stream  | HLS (.m3u8) |
| Control remoto  | MediaSession + MediaController |
| Servicio        | MediaSessionService (foreground) |

### Arquitectura

- **PlaybackService**: `MediaSessionService` que posee el `ExoPlayer` y un `MediaSession`. Gestiona el stream, la notificación en primer plano y las peticiones del Asistente (p. ej. búsqueda por voz "Radio Clásica").
- **MainActivity**: `ComponentActivity` con Compose; obtiene un `MediaController` conectado al servicio y muestra la pantalla de controles.
- **PlayerScreen**: pantalla con zona de textos (título y estado) y dos botones (Play en verde, Stop en rojo) que ocupan el resto del espacio. El botón activo se muestra con fondo blanco.

### Stream

- URL: `https://rtvelivestream.rtve.es/rtvesec/rne/rne_r2_main.m3u8` (RNE R2 – Radio Clásica).

### Integración con el Asistente

- **Reproducir**: la app responde a búsquedas por voz que contengan "radio" y "clasica" (`onAddMediaItems` con `playFromSearch`).
- **Pausar / parar**: cuando la app está reproduciendo, órdenes como "Hey Google, para" o "pausa" se envían a esta sesión de medios.
- Los metadatos del `MediaItem` (título "Radio Clásica") permiten que el sistema y el Asistente identifiquen la app correctamente.

## Cómo construir y ejecutar

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/ude/radioclasica.git
   cd radioclasica
   ```

2. Configurar el SDK de Android (opcional si ya tienes `ANDROID_HOME`):
   - Crear `local.properties` en la raíz con:
     ```properties
     sdk.dir=/ruta/a/tu/Android/sdk
     ```

3. Compilar e instalar en un dispositivo o emulador:
   ```bash
   ./gradlew installDebug
   ```

4. Para generar un APK de depuración sin instalar:
   ```bash
   ./gradlew assembleDebug
   ```
   El APK se genera en `app/build/outputs/apk/debug/`.

## Estructura del proyecto

```
radioclasica/
├── app/
│   ├── src/main/
│   │   ├── java/com/radioclasica/
│   │   │   ├── MainActivity.kt
│   │   │   ├── RadioclasicaApplication.kt
│   │   │   ├── playback/
│   │   │   │   └── PlaybackService.kt
│   │   │   └── ui/
│   │   │       ├── PlayerScreen.kt
│   │   │       └── theme/
│   │   │           └── Theme.kt
│   │   ├── res/
│   │   │   ├── values/
│   │   │   ├── drawable/
│   │   │   ├── mipmap-anydpi-v26/
│   │   │   └── xml/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Licencia

Proyecto de uso personal / educativo. El stream es propiedad de RTVE (RNE). Respeta los términos de uso del servicio de streaming.
