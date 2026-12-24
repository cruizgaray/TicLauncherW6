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
* Hablas al reloj → transcribe con el reconocedor de voz del reloj → consulta **`gemini-2.5-flash` / `gemini-2.0-flash`** con **Google Search Grounding** (clima, noticias y datos actuales) → muestra la respuesta en pantalla y la lee en voz alta por el altavoz.
* Incluye *fallback* automático si una cuenta o modelo no tiene habilitado `google_search`.

---

## Instalación en TicWatch Pro 5 / Atlas (por Wi-Fi, sin cable especial)

1. En el reloj: **Ajustes → Sistema → Acerca de → Versiones → pulsa 7 veces en Número de compilación**.
2. Ve a **Ajustes → Opciones de desarrollador → Depuración ADB** y **Depuración inalámbrica**.
3. Vincula tu PC una sola vez:
   ```powershell
   adb pair IP:PUERTO_PAIR CODIGO
   ```
4. Conecta, instala el APK de *Releases*, otorga el permiso de micrófono a `com.google.android.tts` (necesario en Wear OS 4 para `SpeechRecognizer`) y carga **tu propia** API Key de [Google AI Studio](https://aistudio.google.com/):
   ```powershell
   adb connect IP:PUERTO
   adb -s IP:PUERTO install -r -g TicLauncherW6-v1.0.0.apk
   adb -s IP:PUERTO shell pm grant com.google.android.tts android.permission.RECORD_AUDIO
   adb -s IP:PUERTO shell appops set com.google.android.tts RECORD_AUDIO allow
   adb -s IP:PUERTO shell am start -n com.ticwatch.w6launcher/.MainActivity --es gemini_api_key "TU_GEMINI_API_KEY"
   ```
5. En el reloj, ve a **Ajustes → General → Botón lateral** y asigna **TicLauncher W6** al botón superior para abrirlo con 1 toque. *(La corona central sigue volviendo a la carátula).*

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
