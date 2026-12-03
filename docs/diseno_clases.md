# Diseño de clases y de base de datos · Explorador Andino

**Autora:** Adriana Milenka Torrico Cardoso · Programación III · Segundo Parcial · Grupo 2 ("Explorador de naturaleza y clima")

Este documento explica, en palabras simples, **para qué sirve cada clase y cada tabla** de la app.
Los diagramas fuente están en [`diagrama_clases.puml`](diagrama_clases.puml),
[`diagrama_base_datos.puml`](diagrama_base_datos.puml) y [`diagramas_mermaid.md`](diagramas_mermaid.md).

---

## 1. La idea general: capas (MVVM)

La app se divide en **capas**. Cada capa tiene un solo trabajo y solo "habla" con la capa de abajo:

```
Pantalla (Screen)  →  ViewModel  →  Repositorio  →  API (Retrofit)  y  Base de datos (Room)
       muestra          prepara        decide de          trae datos        guarda datos
                        el estado      dónde sacar         de internet       en el celular
                                       los datos
```

- La **pantalla** no sabe de internet ni de base de datos: solo dibuja lo que le da el ViewModel.
- El **ViewModel** no sabe de Retrofit ni de Room: solo conoce la **interfaz** del repositorio.
- El **repositorio** es el único que llama a Retrofit y a Room.

Así, si mañana cambia la API, solo se toca el repositorio y no las pantallas.

---

## 2. Diagrama de clases

![Diagrama de clases](diagrama_clases.png)

### 2.1 Capa `ui` (Vista + ViewModel)

| Clase | Qué es | Para qué sirve |
|-------|--------|----------------|
| `ClimaUiState` | `data class` | La "foto" de lo que muestra la pantalla Clima: el clima (`clima`, puede ser `null` si aún no hay), si está `cargando` y un posible `error`. |
| `ClimaViewModel` | ViewModel | Pide el clima a `ClimaRepository` y lo expone como `uiState: StateFlow<ClimaUiState>`. `actualizar()` vuelve a pedir los datos (botón Actualizar / Reintentar). |
| `MascotasUiState` | `data class` | La "foto" de la pantalla Mascotas: lista de `razas`, nombres de razas `favoritos`, lista de `datos` de gatos, `cargando` y `error`. |
| `MascotasViewModel` | ViewModel | Usa **dos** repositorios (`RazasRepository` y `DatosGatoRepository`). `actualizar()` pide razas y datos de gatos; `alternarFavorito(raza)` pone o quita el ❤ de una raza. |

> El filtro **"Solo favoritas"** de la pestaña Perros es un estado propio de la pantalla (`soloFavoritas`): usa la
> lista `favoritos` que ya trae `MascotasUiState`, por eso no necesita una clase nueva.

### 2.2 Capa `data` · repositorios

Cada API tiene **su** repositorio: una **interfaz** (el "contrato", lo que se puede pedir) y una **implementación** (`Impl`, el "cómo").

| Interfaz | Funciones | Implementación y sus fuentes de datos (DS) |
|----------|-----------|--------------------------------------------|
| `ClimaRepository` | `observarClima(): Flow<ClimaActual?>` — entrega el clima y avisa cada vez que cambia.<br>`actualizar(): Resultado<Unit>` — pide el clima a internet. | `ClimaRepositoryImpl` → DS remota `OpenMeteoApiService`, DS local `ClimaDao` |
| `RazasRepository` | `observarRazas()`, `observarFavoritos()`, `actualizar(): Resultado<Int>` (devuelve cuántas razas llegaron) y `alternarFavorito(raza)`. | `RazasRepositoryImpl` → DS remota `DogApiService`, DS local `RazaDao` y `FavoritoRazaDao` |
| `DatosGatoRepository` | `observarDatos()`, `actualizar(): Resultado<Int>` (cuántos datos llegaron). | `DatosGatoRepositoryImpl` → DS remota `CatFactsApiService`, DS local `DatoGatoDao` |

**`Mapeadores`** son **funciones de extensión**: "traducen" un objeto de una forma a otra.

| Función | De → a | Cuándo se usa |
|---------|--------|---------------|
| `ClimaResponseDto.aModelo()` | JSON de Open-Meteo → `ClimaActual` | Checkpoint 2 (directo de la API a la pantalla) |
| `RazasResponseDto.aModelos()` | JSON de Dog CEO → `List<Raza>` | Checkpoint 2 |
| `DatoGatoDto.aModelo()` | JSON de Cat Facts → `DatoGato` | Checkpoint 2 |
| `ClimaResponseDto.aEntidad()` | JSON → fila de `clima_cache` | Checkpoint 3 (para guardar en Room) |
| `ClimaEntity.aModelo()` | fila de `clima_cache` → `ClimaActual` | Checkpoint 3 (para leer de Room) |
| `RazasResponseDto.aEntidades()` | JSON → filas de `razas_cache` | Checkpoint 3 |
| `RazaEntity.aModelo()` | fila de `razas_cache` → `Raza` | Checkpoint 3 |
| `DatoGatoDto.aEntidad()` | JSON → fila de `datos_gato_cache` | Checkpoint 3 |
| `DatoGatoEntity.aModelo()` | fila de `datos_gato_cache` → `DatoGato` | Checkpoint 3 |

### 2.3 Capa `model` (dominio)

Son los datos **limpios**, en español, que usa la app. No dependen ni de la API ni de Room.

| Clase | Campos | Nota |
|-------|--------|------|
| `ClimaActual` | `hora`, `temperatura`, `humedad`, `viento`, `unidadTemperatura`, `unidadViento` | Las unidades (°C, km/h) vienen de la API, no se escriben a mano. |
| `Raza` | `nombre`, `subrazas` | `tieneSubrazas()` devuelve `true` si la lista no está vacía (para mostrar los chips o "Sin subrazas"). |
| `DatoGato` | `texto`, `longitud` | El texto viene en inglés, tal como lo da la API. |

### 2.4 Capa `data/remote` (Retrofit)

| Clase | Qué hace |
|-------|----------|
| `RetrofitClient` (`object`) | Un solo lugar donde se crean las 3 APIs. Tiene una URL base por API (todas terminan en `/`) y cada API se crea **solo la primera vez que se usa** (`by lazy`). |
| `OpenMeteoApiService` | `obtenerClima(latitud, longitud, actual, zonaHoraria)` → llama a `forecast?...` |
| `DogApiService` | `obtenerRazas()` → llama a `breeds/list/all` |
| `CatFactsApiService` | `obtenerDatos(limite)` → llama a `facts?limit=10` |

Los **DTO** (*Data Transfer Object*) copian **exactamente** la forma del JSON. Por eso sus campos están en inglés.
Cuando el nombre del JSON tiene guion bajo, se usa `@SerializedName` (si el nombre no coincide, Gson deja el campo
en `null` **sin avisar**):

| DTO | Campos (nombre en Kotlin ← nombre en el JSON) |
|-----|-----------------------------------------------|
| `ClimaResponseDto` | `timezone`, `currentUnits` ← `current_units`, `current` |
| `UnidadesDto` | `temperature2m` ← `temperature_2m`, `relativeHumidity2m` ← `relative_humidity_2m`, `windSpeed10m` ← `wind_speed_10m` |
| `ClimaActualDto` | `time`, `temperature2m`, `relativeHumidity2m`, `windSpeed10m` (mismos `@SerializedName`) |
| `RazasResponseDto` | `message: Map<String, List<String>>` (clave = raza, valor = subrazas), `status` |
| `DatosGatoResponseDto` | `currentPage` ← `current_page`, `data: List<DatoGatoDto>`, `total` |
| `DatoGatoDto` | `fact`, `length` |

### 2.5 Capa `data/local` (Room)

| Clase | Qué hace |
|-------|----------|
| `AppDatabase` | La base de datos `naturaleza.db`. Entrega los 4 DAO. `obtener(context)` asegura que exista **una sola** base de datos en toda la app (*singleton*). |
| `ClimaDao` | `observar()` lee el último clima; `guardar(clima)` lo reemplaza. |
| `RazaDao` | `observarTodas()` lee las razas; `insertarTodas(razas)` las guarda. |
| `FavoritoRazaDao` | `observarNombres()` lee los favoritos; `insertar(favorito)` y `eliminar(nombre)` ponen o quitan el ❤. |
| `DatoGatoDao` | `observarTodos()` lee los datos; `insertarTodos(datos)` los guarda. |
| `ClimaEntity`, `RazaEntity`, `FavoritoRazaEntity`, `DatoGatoEntity` | Cada una es **una fila** de su tabla (ver sección 3). |

Regla: las funciones que **leen** devuelven `Flow` (avisan solas cuando algo cambia); las que **escriben** son `suspend`.

### 2.6 Capa `util`

| Clase | Qué hace |
|-------|----------|
| `Resultado<T>` (`sealed`) | El resultado de pedir algo a internet: o salió bien (`Exito(datos)`) o salió mal (`Error(mensaje)`). Al ser `sealed`, el `when` obliga a manejar los dos casos. |
| `llamarApi { }` | Envuelve cada llamada a la API: si funciona devuelve `Exito`; si no hay internet (`IOException`) o el servidor responde con error (`HttpException`) devuelve `Error` con un mensaje en español. Si la pantalla se cierra (`CancellationException`), la deja pasar para no romper las corrutinas. |

---

## 3. Base de datos Room · `naturaleza.db` (versión 1)

![Diagrama de base de datos](diagrama_base_datos.png)

| Tabla | Columnas | Para qué sirve |
|-------|----------|----------------|
| `clima_cache` | `id` (PK, **siempre 1**), `hora`, `temperatura`, `humedad`, `viento`, `unidadTemperatura`, `unidadViento`, `guardadoEn` | Guarda **una sola fila** con el último clima. Como el `id` siempre es 1, guardar de nuevo **reemplaza** la fila anterior. `guardadoEn` dice cuándo se guardó. |
| `razas_cache` | `nombre` (PK), `subrazas` | Una fila por raza. Las subrazas se guardan como **texto separado por comas** (`"boston,english,french"`), porque Room no guarda listas directamente. |
| `favoritos_razas` | `nombre` (PK), `agregadoEn` | Las razas que la persona marcó con ❤. **Son datos del usuario: nunca se borran al actualizar** la caché. |
| `datos_gato_cache` | `texto` (PK), `longitud` | Los 10 datos curiosos. El propio texto sirve de clave, así no se repite un dato. |

**Relación:** `razas_cache` 1 —— 0..1 `favoritos_razas` por el campo `nombre`: una raza puede estar o no en
favoritos. No se usa una llave foránea a propósito: así, si la caché de razas se reemplaza, los favoritos no se pierden.

**¿Por qué "cache"?** Las tablas que terminan en `_cache` son una **copia** de lo que dio internet, para que la app
funcione sin conexión (*offline-first*): la pantalla siempre lee de Room y, cuando hay internet, se actualiza la copia.
