# Prompts usados con IA — Segundo Parcial

**Autora:** Adriana Milenka Torrico Cardoso

---

## Prompt 0

> Conecta este proyecto (2doParc) con mi repositorio vacío https://github.com/Nox4dr1/2doParcial-PrograIII.git
> 1. git init con la rama main y agrega el remoto origin.
> 2. Revisa que el .gitignore excluya local.properties, /build, /app/build, .gradle y los archivos locales de .idea.
> 3. Crea la carpeta docs/ y el archivo docs/prompts.md con el título "Prompts usados con IA — Segundo Parcial"
>    y mi nombre: Adriana Milenka Torrico Cardoso. Copia en él este prompt como "Prompt 0" con un resumen de lo que hiciste.
> 4. Haz el commit "chore: crea el proyecto base y lo conecta con GitHub" y súbelo con git push -u origin main.
> Mis commits deben salir con mi nombre; si git pide identidad, avísame antes de configurarla.

**Resumen de lo realizado:**

- Se inicializó el repositorio Git con la rama `main` (`git init -b main`) y se agregó el remoto `origin`
  apuntando a `https://github.com/Nox4dr1/2doParcial-PrograIII.git`.
- Se revisó el `.gitignore` raíz: ya excluía `local.properties`, `/build`, `.gradle` y parte de `.idea`.
  Se añadió `/app/build` de forma explícita (además del `app/.gitignore` existente) y más archivos locales
  de `.idea` (`deploymentTargetSelector.xml`, `other.xml`, `studiobot.xml`, `shelf`, etc.), junto con `.kotlin`.
- Se verificó que la identidad de Git ya estaba configurada globalmente con el nombre
  "Adriana Milenka Torrico Cardoso", por lo que no fue necesario configurarla.
- Se creó `docs/prompts.md` con este registro.
- Se hizo el commit `chore: crea el proyecto base y lo conecta con GitHub` y se subió con `git push -u origin main`.

---

## Prompt 1

> Eres mi asistente en el SEGUNDO PARCIAL de Programación III (Android: Kotlin, Jetpack Compose, Material 3,
> MVVM, Retrofit y Room). Está permitido usar IA (modalidad con IA). El proyecto se llama 2doParc y ya está
> conectado a https://github.com/Nox4dr1/2doParcial-PrograIII.git
>
> REGLAS DE TRABAJO (igual que en mi primer parcial):
> - Trabajamos UN checkpoint a la vez. No avances al siguiente hasta que yo te diga "siguiente".
> - Antes de escribir código, dime en una lista qué archivos vas a crear o cambiar, y espera mi OK.
> - Explica con palabras simples (no soy experta en todo) y en español. KDoc en español.
> - Nombres de clases, funciones y variables en español; solo los campos de los DTO copian el JSON.
> - Commits pequeños, en 3.ª persona y con el número de checkpoint, por ejemplo
>   "feat: agrega los servicios de Retrofit de las 3 APIs (checkpoint 2)".
> - Después de CADA prompt mío, agrega a docs/prompts.md el prompt copiado tal cual y un resumen de lo
>   que hiciste y de las decisiones que tomamos (como hice en mi primer parcial).
> - Al terminar cada checkpoint, compila (Build > Make Project). Si algo falla, arréglalo antes de seguir.
>
> CHECKPOINTS DEL EXAMEN (100 puntos):
> - Habilitador: el proyecto compila.
> - Checkpoint 1 · Diseño de clases y base de datos (20 pts).
> - Checkpoint 2 · Implementación de APIs (40 pts).
> - Checkpoint 3 · Implementación de base de datos (40 pts).
>
> MI GRUPO (Grupo 2: "Explorador de naturaleza y clima") Y SUS APIs, tal como vienen en el enunciado:
> | API         | Endpoint                                                                                                                                              | Descripción |
> | Open-Meteo  | https://api.open-meteo.com/v1/forecast?latitude=-16.5&longitude=-68.15&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=America%2FLa_Paz | Temperatura, humedad y velocidad del viento en La Paz |
> | Dog CEO API | https://dog.ceo/api/breeds/list/all                                                                                                                    | Listado de razas y subrazas de perros |
> | Cat Facts   | https://catfact.ninja/facts?limit=10                                                                                                                   | Diez datos curiosos sobre gatos |
>
> FORMA REAL DEL JSON (ya lo probé; no inventes otros campos):
> 1) Open-Meteo:
> { "latitude": -16.55, "longitude": -68.12, "timezone": "America/La_Paz", "elevation": 3767,
>   "current_units": { "time": "iso8601", "interval": "seconds", "temperature_2m": "°C",
>                      "relative_humidity_2m": "%", "wind_speed_10m": "km/h" },
>   "current": { "time": "2026-12-03T08:00", "interval": 900, "temperature_2m": 9.3,
>                "relative_humidity_2m": 87, "wind_speed_10m": 6.6 } }
> 2) Dog CEO: "message" es un OBJETO: cada clave es una raza y su valor es la lista de subrazas.
> { "message": { "affenpinscher": [], "african": ["wild"], "australian": ["kelpie","shepherd"],
>                "bulldog": ["boston","english","french"], ... }, "status": "success" }
>    → DTO: message: Map<String, List<String>>
> 3) Cat Facts:
> { "current_page": 1, "data": [ { "fact": "A group of cats is called a “clowder.”", "length": 38 }, ... ],
>   "per_page": 10, "last_page": 34, "total": 332, ... }
>    → solo necesito current_page, data (fact, length) y total.
> Usa @SerializedName en los campos con guion bajo (current_units, temperature_2m, relative_humidity_2m,
> wind_speed_10m, current_page). Recuerda: si un nombre no coincide y no hay @SerializedName, el campo
> queda null sin error.
>
> DISEÑO (Checkpoint 1): yo tengo listos los diagramas, hechos aparte. ANTES de las preguntas, pídeme que
> suba estos 5 archivos a la carpeta docs/ del proyecto y espera a que te confirme que ya los copié:
>   1. docs/diagrama_clases.png
>   2. docs/diagrama_base_datos.png
>   3. docs/diagrama_clases.puml
>   4. docs/diagrama_base_datos.puml
>   5. docs/diagramas_mermaid.md
> Cuando te confirme, verifica que los 5 existan en docs/ (si falta alguno, dime cuál) y léelos.
> Respeta EXACTAMENTE esas clases, funciones y tablas:
> - MVVM: ui (Screen + ViewModel + UiState) → data (repositorio: interfaz + implementación) → data/remote
>   (Retrofit) y data/local (Room) → model.
> - Un repositorio por API: ClimaRepository, RazasRepository, DatosGatoRepository (interfaces) con sus
>   implementaciones; cada uno usa su ApiService (DS remota) y su DAO (DS local).
> - ClimaViewModel usa ClimaRepository. MascotasViewModel usa DOS repositorios (Razas y DatosGato).
> - DTO separados del modelo, con Mapeadores.kt (funciones de extensión DTO → Entity → modelo).
> - util/Resultado (sealed: Exito/Error) y util/llamarApi { } (atrapa IOException y HttpException,
>   relanza CancellationException).
> - Room "naturaleza.db" versión 1: clima_cache, razas_cache, favoritos_razas y datos_gato_cache.
> - RetrofitClient: object con una baseUrl por API (terminan en "/"), val xxxApi by lazy.
> - Solo los repositorios llaman a Retrofit y a Room; los ViewModels dependen de las interfaces.
> Si al implementar algo debe cambiar respecto al diagrama, AVÍSAME antes para actualizar el diagrama.
>
> ANTES DE HACER NADA, hazme entre 6 y 8 preguntas de opción múltiple (marca una opción recomendada) para
> definir: nombre visible de la app, estética y colores, cómo navegar entre Clima y Mascotas (barra inferior,
> pestañas o menú), qué mostrar en cada tarjeta, cómo mostrar las subrazas, si los datos de gatos se muestran
> en inglés tal cual, y cómo se verán los estados de carga, error y "sin datos". Mi propuesta de estética,
> para que la uses como opción recomendada:
>   "Andino natural": primario verde bosque #2E7D5B, secundario azul cielo #3A86C8, terciario arena
>   #E0A458, fondo crema #F7F5EF; tarjetas con esquinas de 16 dp; íconos de Material; un encabezado con
>   la temperatura grande en la pantalla Clima; chips para las subrazas; corazón para favoritos.
> Usa el tema Material 3 del proyecto (Color.kt / Theme.kt) con dynamicColor = false, y nunca colores
> sueltos en las pantallas: siempre MaterialTheme.colorScheme.
>
> PLAN DESPUÉS DE MIS RESPUESTAS:
> Checkpoint 1 (docs):
>   - docs/diseno_clases.md: explica cada clase y cada tabla en palabras simples, con el diagrama embebido.
>   - README.md: nombre de la app, tabla de las 3 APIs, arquitectura, diagramas (imagen + Mermaid).
>   - Commit: "docs: agrega diagrama de clases y de base de datos (checkpoint 1)".
> Checkpoint 2 (APIs), un commit por paso:
>   1. Dependencias (Retrofit, converter-gson, logging-interceptor, coroutines-android,
>      lifecycle-viewmodel-compose, navigation-compose) y permiso INTERNET.
>   2. util/Resultado.kt y util/LlamarApi.kt.
>   3. DTOs, los 3 ApiService y RetrofitClient.
>   4. Modelos y mapeadores DTO → modelo.
>   5. Repositorios (interfaz + implementación) que por ahora devuelven Resultado<…> desde la API.
>   6. ViewModels con StateFlow<UiState> y viewModelScope.
>   7. Pantallas Clima y Mascotas (pestañas Perros y Gatos) con cargando / error + Reintentar / datos.
>   8. Navegación.
> Checkpoint 3 (Room, offline-first), un commit por paso:
>   9. Room con KSP (versiones compatibles con el Kotlin del proyecto).
>   10. Entidades y DAOs (lecturas con Flow sin suspend; escrituras con suspend; OnConflictStrategy.REPLACE).
>   11. AppDatabase singleton (@Volatile + synchronized).
>   12. Mapeadores Entity ↔ modelo.
>   13. Repositorios cache-first: la pantalla SIEMPRE lee de Room; actualizar() pide la API y guarda en Room;
>       si la API falla, lo guardado se sigue viendo. Al abrir, si Room ya tiene datos, no llamar a la API.
>   14. Favoritos de razas (corazón) en favoritos_razas, que nunca se borran al actualizar.
>   15. ViewModels como AndroidViewModel; MascotasViewModel combina razas + favoritos + datos con
>       combine(...).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ...).
>   16. README: sección de base de datos y cómo probar sin internet.
>
> VERIFICACIÓN FINAL: compila; con internet se ven los 3 bloques; en modo avión, tras cerrar y abrir la app,
> los datos siguen visibles; 2 razas favoritas siguen marcadas al reabrir; Database Inspector muestra las 4 tablas.
>
> Empieza pidiéndome los 5 archivos de docs/. Cuando estén verificados, hazme SOLO las preguntas.

**Resumen de lo realizado:**

- Se registraron las reglas de trabajo, los checkpoints, las 3 APIs del Grupo 2, la forma real del JSON
  y el plan por pasos.
- Se pidió subir los 5 archivos de diagramas a `docs/` antes de hacer preguntas o escribir código.
- Todavía no se escribió código ni se hicieron commits: se espera la confirmación de que los archivos están en `docs/`.

---

## Prompt 2

> @diagramas_mermaid.md @diagrama_clases.puml @diagrama_base_datos.puml aqui tiene sloa archivos añadelos en docs/
> (se adjuntaron además las imágenes del diagrama de clases y del diagrama de base de datos)

**Resumen de lo realizado:**

- Se copiaron a `docs/` los 5 archivos desde la carpeta Descargas:
  - `diagrama_clases.png` (desde `diagrama_clases_progIII_2doParc.png`)
  - `diagrama_base_datos.png` (desde `diagrama_base_datos_ProgIII_2doParc.png`)
  - `diagrama_clases.puml`, `diagrama_base_datos.puml` y `diagramas_mermaid.md`
- Decisión: en Descargas había otro `diagrama_clases.png` del 19/11 (primer parcial). No se usó; se tomaron las
  imágenes `*_2doParc.png`, que tienen el mismo tamaño que las imágenes adjuntadas en el chat.
- Se verificó que los 5 existen y se leyeron los 3 archivos de texto.
- Se hicieron las preguntas de diseño (nombre, estética, navegación, tarjetas, subrazas, idioma de los datos de
  gatos, estados de carga/error/vacío) antes de escribir código.

---

## Prompt 3

> dame las preguntas en el chat porque no puedo verlas por favor para continuar y sobre estas preguntas
>
> Android Studio me pasó un AGENTS.md de tu carpeta Descargas. Es del primer parcial (proyecto "Sistema de cuidados"). Dice que no use ViewModel, Room ni Retrofit, que no toque build.gradle.kts y que no ejecute comandos de Git. Para este proyecto voy a seguir solo las reglas de este mensaje, porque este examen pide justamente esas herramientas. En cuanto a los commits, como en el Prompt 0: ¿los hago y los subo yo al final de cada paso, o prefieres hacerlos tú? Contéstame cuando me confirmes lo de los archivos.
>
> ignora el agents.md DE AQUI PARA ADELANTE . de los commits puedes hacerlos a mi nombre? sino damelos apra que los haga yo

**Resumen y decisiones:**

- Decisión: se ignora el `AGENTS.md` del primer parcial; solo valen las reglas del Prompt 1.
- Decisión: el asistente hace los commits (y el push) a nombre de Adriana Milenka Torrico Cardoso, con la identidad
  global de Git ya configurada, al terminar cada paso.
- Las 8 preguntas de diseño se escribieron directamente en el chat, porque el cuadro de preguntas no se veía.

---

## Prompt 4

> 1.a, 2a pero con letra altamente legible. 3a.4.a, 5a. 6.a.7a.8b pero tal vez un filtro añadido

**Decisiones de diseño tomadas:**

| # | Tema | Decisión |
|---|------|----------|
| 1 | Nombre visible | **Explorador Andino** (en el README se aclara: Grupo 2, "Explorador de naturaleza y clima") |
| 2 | Estética | **"Andino natural"**: verde bosque #2E7D5B, azul cielo #3A86C8, arena #E0A458, fondo crema #F7F5EF; tarjetas de 16 dp; íconos de Material; solo tema claro; **tipografía altamente legible** |
| 3 | Navegación | **Barra inferior** con Clima y Mascotas (navigation-compose) |
| 4 | Pantalla Clima | **Encabezado** con temperatura grande, "La Paz" y hora + tarjetas de Humedad y Viento + botón Actualizar |
| 5 | Razas | **Tarjeta con chips** de subrazas, ❤ de favorito, "Sin subrazas" si no tiene |
| 6 | Datos de gatos | **En inglés tal cual**, con una nota en español que lo aclara |
| 7 | Estados | **Centrados**: Cargando (círculo + texto), Error (⚠ + mensaje + Reintentar), Sin datos (+ Actualizar); con caché, el error va en Snackbar |
| 8 | Orden de razas | **Alfabético** con ❤ marcado, más un **filtro "Solo favoritas"** |

**Resumen:** se registraron las decisiones y se presentó la lista de archivos del Checkpoint 1 para su aprobación.
También se señalaron pequeñas diferencias entre los diagramas para decidir si se corrigen.

---

## Prompt 5

> ok la lista de archivosusa la opcion Recomendado: agregar a Mapeadores las funciones ClimaResponseDto.aModelo(), RazasResponseDto.aModelos() y DatoGatoDto.aModelo(). Se usan en el Checkpoint 2 y se mantienen después. corrige b y c.  ademas toma en cuenta estas consideraciones:
> Usa las versiones que ya me funcionan en otro proyecto con este mismo entorno: retrofit 2.11.0, converter-gson 2.11.0, logging-interceptor 4.12.0, kotlinx-coroutines-android 1.10.2, lifecycle-viewmodel-compose 2.11.0, Room 2.8.5 con KSP 2.3.5.
>
> Agrega en app/src/main/keepRules/rules.keep una regla -keep para las clases DTO de data/remote, para que Gson funcione en release.

**Resumen de lo realizado (Checkpoint 1):**

- Cambios en los diagramas:
  - `diagrama_clases.puml`: se agregaron a `Mapeadores` `ClimaResponseDto.aModelo()`, `RazasResponseDto.aModelos()` y
    `DatoGatoDto.aModelo()` (DTO → modelo, para el Checkpoint 2). También se agregaron las flechas
    `RazasRepositoryImpl ..> LlamarApi` y `DatosGatoRepositoryImpl ..> LlamarApi`.
  - `diagramas_mermaid.md`: se agregó `tieneSubrazas() Boolean` a `Raza`.
  - Pendiente: la autora debe regenerar `diagrama_clases.png` desde el `.puml` actualizado.
- Se creó `docs/diseno_clases.md`, que explica cada capa, clase y tabla en palabras simples, con los diagramas embebidos.
- Se creó `README.md` con el nombre de la app, la tabla de APIs, las tecnologías, la arquitectura, el diseño visual
  y los diagramas (imagen y Mermaid).
- Se compiló el proyecto (habilitador) y se hizo el commit `docs: agrega diagrama de clases y de base de datos (checkpoint 1)`.

**Decisiones para el Checkpoint 2 y el Checkpoint 3 (se aplicarán en su paso, no ahora):**

- Versiones fijadas: retrofit 2.11.0, converter-gson 2.11.0, logging-interceptor 4.12.0,
  kotlinx-coroutines-android 1.10.2, lifecycle-viewmodel-compose 2.11.0, Room 2.8.5 y KSP 2.3.5.
- En el paso 3 (DTOs) se agregará a `app/src/main/keepRules/rules.keep` una regla `-keep` para los DTO de
  `data/remote`, para que Gson funcione en la versión release.

---

## Prompt 6

> 1. Sí, usa lifecycle-viewmodel-compose 2.11.1, la misma versión que lifecycle-runtime-ktx.
>    En libs.versions.toml reutiliza la misma referencia (version.ref = "lifecycleRuntimeKtx")
>    para que las dos queden siempre iguales.
> 2. Deja minSdk = 24. Este proyecto no usa java.time: la hora del clima se guarda como String.
>    No cambies nada en eso.
> Puedes seguir con el paso 1.

**Resumen de lo realizado (Checkpoint 2 · paso 1: dependencias y permiso):**

- `gradle/libs.versions.toml`: se agregaron las versiones `retrofit = 2.11.0` (para retrofit y converter-gson),
  `okhttp = 4.12.0` (logging-interceptor), `coroutines = 1.10.2` y `navigationCompose = 2.10.2`, junto con sus librerías.
  `lifecycle-viewmodel-compose` reutiliza `version.ref = "lifecycleRuntimeKtx"` (2.11.1).
- `app/build.gradle.kts`: se agregaron las 6 dependencias, cada una con un comentario en español.
- `AndroidManifest.xml`: se agregó el permiso `android.permission.INTERNET`.
- Decisiones:
  - `minSdk` se queda en 24 y la hora del clima se guarda como `String` (no se usa `java.time`).
  - Para navigation-compose no había una versión indicada; se usó la última estable, 2.10.2.
  - Android Studio sugiere versiones más nuevas (Retrofit 3, OkHttp 5); se mantienen las indicadas porque ya
    funcionan en este entorno.
- Se compiló (`assembleDebug`) sin errores. Commit:
  `build: agrega Retrofit, corrutinas, ViewModel, navegación y permiso INTERNET (checkpoint 2)`.

---

## Prompt 7

> ok
> Sí, usa navigation-compose 2.10.2. Es la última estable y es compatible con mi compileSdk 37 y AGP 9.5.3.
> Ponla en libs.versions.toml con su propia referencia de versión (navigation no viene en el BOM de Compose).
> Anota en docs/prompts.md que la versión la eligió el agente y que yo la confirmé.
> añade el diagrama actualizado que te estoy mandando
> Puedes seguir.
> (se adjuntó la imagen regenerada del diagrama de clases)

**Resumen y decisiones:**

- **navigation-compose 2.10.2:** la versión la **eligió el agente** (la última estable) y la **confirmó la autora**.
  Ya estaba en `libs.versions.toml` con su propia referencia, `navigationCompose = "2.10.2"`, porque Navigation no
  viene en el BOM de Compose. No hubo que cambiar nada.
- Se reemplazó `docs/diagrama_clases.png` por la imagen regenerada, que ya incluye los mapeadores DTO → modelo y
  las flechas de los 3 repositorios a `LlamarApi`. Commit:
  `docs: actualiza la imagen del diagrama de clases con los mapeadores DTO a modelo (checkpoint 1)`.
- **Checkpoint 2 · paso 2:**
  - `util/Resultado.kt`: `sealed class Resultado<out T>` con `Exito<T>(datos)` y `Error(mensaje)`. `Error` extiende
    `Resultado<Nothing>`, así un mismo error sirve para cualquier tipo de dato.
  - `util/LlamarApi.kt`: `suspend fun <T> llamarApi(bloque)`. Devuelve `Exito` si la llamada funciona; si hay
    `IOException` o `HttpException` devuelve `Error` con un mensaje en español, y relanza `CancellationException`.
  - Se compiló sin errores. Commit: `feat: agrega Resultado y llamarApi para manejar errores de red (checkpoint 2)`.

---

## Prompt 8

> ok continua.Cambio de ritmo por tiempo de examen:
> - Dtodo okentro de cada checkpoint ya NO me pidas OK por cada paso. Haz todos los pasos seguidos.
> - Al final del checkpoint compila. Si compila, haz commit y push, y recién ahí muéstrame un resumen corto.
> - Solo detente si vas a desviarte del diagrama o si un error no se resuelve en un intento.
> - Pantallas simples y funcionales primero. La estética, solo si sobra tiempo al final.
> - Sigue anotando cada prompt en docs/prompts.md.
> Continúa conlos siguientes checkpoints y preguntame solamente si es necesario

**Resumen del Checkpoint 2 (pasos 3 a 8), hecho de corrido:**

- **Paso 3:**
  - DTO en `data/remote/dto/` con `@SerializedName` en todos los campos.
  - `OpenMeteoApiService` (valores por defecto de La Paz), `DogApiService` y `CatFactsApiService`.
  - `RetrofitClient`: un `object` con 3 URL base, un `OkHttpClient` compartido (15 s de espera y log `BODY`)
    y `by lazy`.
  - Regla en `rules.keep`: `-keep class com.upb.a2doparc.data.remote.dto.** { *; }` y `-keepattributes Signature, *Annotation*`.
- **Paso 4:** modelos `ClimaActual`, `Raza` (con `tieneSubrazas()`) y `DatoGato`. En `data/Mapeadores.kt`:
  `ClimaResponseDto.aModelo()`, `RazasResponseDto.aModelos()` (orden alfabético) y `DatoGatoDto.aModelo()`.
- **Paso 5:** los 3 repositorios (interfaz e implementación) con las funciones del diagrama.
  - Decisión: en este checkpoint las implementaciones guardan lo recibido **en memoria** (`MutableStateFlow`).
    Así `observarX()` y `actualizar()` ya tienen la forma final y en el Checkpoint 3 solo se cambia la memoria por Room.
- **Paso 6:** `ClimaViewModel` y `MascotasViewModel`.
  - Juntan con `combine(...).stateIn(viewModelScope, WhileSubscribed(5_000), ...)` los datos del repositorio con
    `cargando` y `error`.
  - Al abrir solo llaman a la API si no hay datos.
  - Tienen repositorios por defecto, así `viewModel()` los crea sin una fábrica.
- **Paso 7:**
  - `ui/comun/Estados.kt` (Cargando, Error + Reintentar, Sin datos).
  - `ClimaScreen`: temperatura grande, "La Paz", hora, tarjetas de Humedad y Viento, botón Actualizar y Snackbar
    si falla con datos ya visibles.
  - `MascotasScreen`: pestañas Perros y Gatos; tarjetas de razas con chips de subrazas o "Sin subrazas" y ❤;
    filtro "Solo favoritas"; datos de gatos en inglés con una nota.
  - Cada pantalla tiene su `@Preview`.
- **Paso 8:** `ui/navegacion/NavegacionApp.kt` con `Scaffold`, barra superior "Explorador Andino", `NavigationBar`
  (Clima / Mascotas) y `NavHost` con rutas de texto. `MainActivity` ahora muestra `NavegacionApp()`.
- **Tema:** paleta "Andino natural" con `dynamicColor = false` y tipografía más grande (cuerpo de 18 sp).
  `app_name` = "Explorador Andino".
- **Decisiones para no agregar dependencias:** los íconos de la barra inferior son emojis (☀, 🐾) y el ❤ usa dos
  vectores propios (`ic_favorito.xml` e `ic_favorito_borde.xml`), porque `material-icons` no viene incluido en Material 3.
  Las pantallas usan `collectAsState()`, porque `lifecycle-runtime-compose` no está en las dependencias.
- Se compiló (`assembleDebug`) sin errores. No había emulador conectado, así que queda pendiente la prueba en un dispositivo.

**Resumen del Checkpoint 3 (pasos 9 a 16), hecho a continuación con el mismo prompt:**

- **Paso 9:** Room 2.8.5 (`room-runtime`, `room-ktx` y `room-compiler` con `ksp`) y el plugin KSP 2.3.5,
  registrados en `libs.versions.toml` y en los dos `build.gradle.kts`. Se compiló primero solo con esto, para
  confirmar que KSP 2.3.5 funciona con AGP 9.5.3 y Kotlin 2.2.10.
- **Paso 10:** `data/local/Entidades.kt` (`clima_cache`, `razas_cache`, `favoritos_razas`, `datos_gato_cache`) y
  `data/local/Daos.kt`: lecturas con `Flow` sin `suspend`, escrituras `suspend` y `OnConflictStrategy.REPLACE`.
- **Paso 11:** `AppDatabase` con `naturaleza.db` versión 1 y `obtener(context)` *singleton* (`@Volatile` y `synchronized`).
  Se usa `exportSchema = false`.
- **Paso 12:** en `Mapeadores.kt`: `aEntidad()`, `aEntidades()` (subrazas unidas con comas) y `aModelo()` desde
  cada Entity (separa las subrazas y descarta textos vacíos). Se mantienen los mapeadores DTO → modelo del diagrama.
- **Paso 13:** los repositorios son *cache-first*:
  - `observarX()` lee de Room;
  - `actualizar()` llama a la API y guarda en Room;
  - si la API falla, Room no se toca.
  - Los ViewModels no llaman a la API al abrir si Room ya tiene datos.
- **Paso 14:** `alternarFavorito` lee los favoritos actuales con `first()` e inserta o elimina en `favoritos_razas`.
  Esa tabla nunca se borra al actualizar.
- **Paso 15:** `ClimaViewModel` y `MascotasViewModel` pasan a ser `AndroidViewModel(application)` y crean sus
  repositorios con `AppDatabase.obtener(application)`. `MascotasViewModel` combina razas, favoritos, datos,
  cargando y error con `combine(...).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ...)`.
- **Paso 16:** el README tiene la sección "Base de datos y modo sin internet" con los pasos para probar en modo avión
  y con Database Inspector.
- No hubo desvíos del diagrama: se respetaron las mismas clases, funciones y tablas. Las entidades y los DAO se
  agruparon en dos archivos (`Entidades.kt` y `Daos.kt`) para que sea más fácil leerlos.
- Se compiló (`assembleDebug`) sin errores. La verificación final en el emulador queda pendiente para la autora.

---

## Prompt 9

> no puedo apretar play para probar

**Resumen:**

- Causa: Android Studio no había terminado de sincronizar Gradle (la sincronización anterior se cortó por tiempo),
  y sin sincronizar el botón ▶ queda desactivado.
- Se volvió a sincronizar y esta vez terminó bien. Se detectaron 2 dispositivos: un celular físico y `emulator-5554`.
- Prueba en el emulador: se instaló el APK de depuración y se abrió la app.
  - No hubo errores de ejecución.
  - Open-Meteo respondió `200 OK`.
  - La pestaña Perros muestra las razas de Dog CEO con sus chips de subrazas (por ejemplo, African → wild) y el ❤.
- No se cambió código.
