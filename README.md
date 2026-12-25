# TicLauncher W6 + Gemini (Wear OS 4 — TicWatch Pro 5 / Atlas)

Launcher ligero y cliente nativo de **Gemini** para **TicWatch Pro 5** y **TicWatch Atlas** (Wear OS 4 / Android 13), creado para la comunidad sin necesidad de *root* ni modificar el sistema.

> **Aviso:** Proyecto gratuito y de código abierto de la comunidad. No está afiliado con Mobvoi ni con Google. **El APK no incluye ninguna API Key de Gemini**: cada usuario debe usar su propia clave gratuita de Google AI Studio.

---

## Características

### 1. Launcher con 3 vistas intercambiables (mantén pulsado para elegir)
* **Planeta:** nube radial **4 + 12** con arrastre libre en **2D (incluidas diagonales)**, inercia suave y corona giratoria.
* **Cuadrícula:** **3 columnas verticales** con la columna central desfasada (estilo *honeycomb* alternado).
* **Lista:** tambor circular con curvatura real (`√(1 − d²)`), foco central ampliado y **4–5 apps simultáneas** en pantalla.
* **Iconos Material / Original:** alternables desde el selector *"Elegir vista"*.
* **Fluidez optimizada:** compilado con **R8 + `shrinkResources`** (**`~1.76 MB`**), animaciones en `graphicsLayer` y respuesta háptica.
* **Integración nativa:** `windowSwipeToDismiss` activo (deslizar desde la izquierda vuelve a la carátula) y soporte completo de **corona giratoria**.

### 2. Gemini nativo con voz + búsqueda web en tiempo real + TTS
* **Multilenguaje automático (`v1.1.1`):** interfaz, reconocimiento de voz, TTS y respuestas de Gemini se adaptan al idioma del reloj (**English, Español, Português, Français, Deutsch, Italiano**).
* Hablas al reloj → transcribe con el reconocedor de voz del reloj → consulta **`gemini-3.5-flash-lite`** (con opción de cambiar a `gemini-2.5-flash` / `gemini-2.0-flash`) → muestra la respuesta en pantalla y la lee en voz alta por el altavoz.
* Incluye *fallback* automático si una cuenta o modelo no tiene habilitado `google_search`.

---

## Cómo configurar Gemini (paso a paso)

**Importante:** El APK no incluye ninguna API Key por seguridad. Cada usuario debe crear y usar su propia clave gratuita de Google AI Studio.

1. **Obtén tu API Key gratuita de Gemini:**
   * Entra a [Google AI Studio](https://aistudio.google.com/app/apikey) con tu cuenta de Google.
   * Pulsa **"Create API key"** y copia la clave generada (empieza por `AIza...`).
   * *No compartas esa clave públicamente.*

2. **Otorga el permiso de micrófono al servicio de voz del reloj (obligatorio en Wear OS 4):**
   En los TicWatch Pro 5 / Atlas, `SpeechRecognizer` usa `com.google.android.tts`. Sin este permiso el reloj dirá *"Falta permiso de micrófono"*:
   ```powershell
   adb -s IP:PUERTO shell pm grant com.google.android.tts android.permission.RECORD_AUDIO
   adb -s IP:PUERTO shell appops set com.google.android.tts RECORD_AUDIO allow
   ```

3. **Guarda tu clave en el reloj desde tu PC (sin escribirla en la pantalla pequeña):**
   ```powershell
   adb -s IP:PUERTO shell am start -n com.ticwatch.w6launcher/.MainActivity --es gemini_api_key "TU_GEMINI_API_KEY"
   ```
   *(La clave se guarda localmente en el reloj y no se borra al actualizar el APK).*

4. **Úsalo:**
   * Abre **TicLauncher W6** → pulsa la burbuja **Gemini** → toca el **micrófono** y habla en tu idioma.
   * Gemini responde en pantalla y lee la respuesta en voz alta (**TTS**).
   * En **Ajustes W6** puedes activar/desactivar la voz TTS y cambiar entre `gemini-3.5-flash-lite`, `gemini-2.5-flash` y `gemini-2.0-flash`.

### Solución rápida de problemas (Gemini)
* **"Reconocimiento de voz no disponible en este reloj"** *(ocurre en algunos TicWatch Atlas de fábrica)*:
  Abre **Google Play Store** en el reloj, busca y actualiza **"Reconocimiento y síntesis de voz de Google"** (`com.google.android.tts`), y luego vuelve a ejecutar el comando `pm grant` del paso 2.
* **"Los datos en tiempo real de la web no están disponibles"** *(clima, noticias, dólar, deportes)*:
  Las **API Keys gratuitas** de Google AI Studio permiten usar Gemini normalmente, pero devuelven error **`429`** en **Google Search Grounding (`google_search`)**. Para habilitar búsqueda web en vivo, activa facturación (*Pay-as-you-go*) en Google AI Studio. Para evitar datos inventados, la app avisa cuando la búsqueda en vivo no está disponible.

---

## Instalación en TicWatch Pro 5 / Atlas (por Wi-Fi, sin cable especial)

1. En el reloj: **Ajustes → Sistema → Acerca de → Versiones → pulsa 7 veces en Número de compilación**.
2. Ve a **Ajustes → Opciones de desarrollador → Depuración ADB** y **Depuración inalámbrica**.
3. Vincula tu PC una sola vez:
   ```powershell
   adb pair IP:PUERTO_PAIR CODIGO
   ```
4. Conecta e instala el APK descargado desde **Releases**:
   ```powershell
   adb connect IP:PUERTO
   adb -s IP:PUERTO install -r -g TicLauncherW6-v1.0.0.apk
   ```
5. Sigue los **pasos 2 y 3 de la sección de Gemini** arriba para habilitar el micrófono y cargar tu clave.
6. En el reloj, ve a **Ajustes → General → Botón lateral** y asigna **TicLauncher W6** al botón superior para abrirlo con 1 toque. *(La corona central sigue volviendo a la carátula y deslizar desde la izquierda cierra el launcher).*

---

## Compilar desde código fuente
Requisitos: JDK 17 y Android SDK (`platforms/android-35`, `build-tools/35.0.0`).
1. Crea `local.properties` con tu ruta de SDK (`sdk.dir=...`).
2. Ejecuta:
   ```powershell
   gradle assembleRelease
   ```
   El APK optimizado se genera en `app/build/outputs/apk/release/app-release.apk`.

---

## Licencia
MIT — Consulta [LICENSE](LICENSE).
