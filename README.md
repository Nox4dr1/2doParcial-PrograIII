# Explorador Andino 🌄

App Android del **Grupo 2 · "Explorador de naturaleza y clima"** — Segundo Parcial de **Programación III** (UPB).

**Autora:** Adriana Milenka Torrico Cardoso

Muestra el **clima actual de La Paz**, el **listado de razas y subrazas de perros** (con favoritas ❤) y
**diez datos curiosos sobre gatos**. Funciona también **sin internet** gracias a una caché local en Room.

---

## APIs usadas

| API | Endpoint | Descripción |
|-----|----------|-------------|
| Open-Meteo | `https://api.open-meteo.com/v1/forecast?latitude=-16.5&longitude=-68.15&current=temperature_2m,relative_humidity_2m,wind_speed_10m&timezone=America%2FLa_Paz` | Temperatura, humedad y velocidad del viento en La Paz |
| Dog CEO API | `https://dog.ceo/api/breeds/list/all` | Listado de razas y subrazas de perros |
| Cat Facts | `https://catfact.ninja/facts?limit=10` | Diez datos curiosos sobre gatos (en inglés) |

## Tecnologías

Kotlin · Jetpack Compose · Material 3 · MVVM (ViewModel + StateFlow) · Retrofit + Gson · Corrutinas · Room · Navigation Compose

## Arquitectura (MVVM)

```
ui (Screen + ViewModel + UiState)
        │  depende solo de las interfaces de repositorio
        ▼
data (ClimaRepository · RazasRepository · DatosGatoRepository + sus Impl)
        │                                    │
        ▼                                    ▼
data/remote (Retrofit: ApiService + DTO)   data/local (Room: DAO + Entity)
        │                                    │
        └───────────── Mapeadores ───────────┘
                          ▼
                 model (ClimaActual · Raza · DatoGato)
```

- **Un repositorio por API**, cada uno con su fuente remota (ApiService) y su fuente local (DAO).
- `ClimaViewModel` usa `ClimaRepository`; `MascotasViewModel` usa `RazasRepository` y `DatosGatoRepository`.
- **Solo los repositorios** llaman a Retrofit y a Room.
- Los **DTO** copian el JSON; los **modelos** son los datos limpios en español; los **Mapeadores** traducen entre ellos.
- `util/Resultado` (`Exito` / `Error`) y `util/llamarApi { }` manejan los errores de red sin que la app se cierre.

Explicación detallada de cada clase y tabla: **[docs/diseno_clases.md](docs/diseno_clases.md)**.

## Diseño visual

| Aspecto | Decisión |
|---------|----------|
| Estética | "Andino natural": verde bosque `#2E7D5B`, azul cielo `#3A86C8`, arena `#E0A458`, fondo crema `#F7F5EF` |
| Lectura | Tipografía altamente legible y tamaños grandes |
| Navegación | Barra inferior: **Clima** y **Mascotas** (pestañas Perros y Gatos) |
| Clima | Temperatura grande, "La Paz" y hora + tarjetas de Humedad y Viento |
| Perros | Tarjetas con chips de subrazas, ❤ para favoritas, orden alfabético y filtro "Solo favoritas" |
| Gatos | Datos en inglés tal cual, con una nota en español |
| Estados | Cargando, Error con botón Reintentar y "Sin datos" |

---

## Diagramas

### Diagrama de clases

![Diagrama de clases](docs/diagrama_clases.png)

Fuente PlantUML: [docs/diagrama_clases.puml](docs/diagrama_clases.puml)

```mermaid
classDiagram
direction LR

class ClimaViewModel {
  -repositorio: ClimaRepository
  +uiState: StateFlow~ClimaUiState~
  +actualizar()
}
class MascotasViewModel {
  -razasRepositorio: RazasRepository
  -datosRepositorio: DatosGatoRepository
  +uiState: StateFlow~MascotasUiState~
  +actualizar()
  +alternarFavorito(raza: Raza)
}
class ClimaUiState {
  +clima: ClimaActual?
  +cargando: Boolean
  +error: String?
}
class MascotasUiState {
  +razas: List~Raza~
  +favoritos: Set~String~
  +datos: List~DatoGato~
  +cargando: Boolean
  +error: String?
}

class ClimaRepository {
  <<interface>>
  +observarClima() Flow~ClimaActual?~
  +actualizar() Resultado~Unit~
}
class RazasRepository {
  <<interface>>
  +observarRazas() Flow~List~Raza~~
  +observarFavoritos() Flow~Set~String~~
  +actualizar() Resultado~Int~
  +alternarFavorito(raza: Raza)
}
class DatosGatoRepository {
  <<interface>>
  +observarDatos() Flow~List~DatoGato~~
  +actualizar() Resultado~Int~
}
class ClimaRepositoryImpl
class RazasRepositoryImpl
class DatosGatoRepositoryImpl

class OpenMeteoApiService {
  <<interface>>
  +obtenerClima(latitud, longitud, actual, zonaHoraria) ClimaResponseDto
}
class DogApiService {
  <<interface>>
  +obtenerRazas() RazasResponseDto
}
class CatFactsApiService {
  <<interface>>
  +obtenerDatos(limite: Int) DatosGatoResponseDto
}

class ClimaDao {
  <<interface>>
  +observar() Flow~ClimaEntity?~
  +guardar(clima: ClimaEntity)
}
class RazaDao {
  <<interface>>
  +observarTodas() Flow~List~RazaEntity~~
  +insertarTodas(razas: List~RazaEntity~)
}
class FavoritoRazaDao {
  <<interface>>
  +observarNombres() Flow~List~String~~
  +insertar(favorito: FavoritoRazaEntity)
  +eliminar(nombre: String)
}
class DatoGatoDao {
  <<interface>>
  +observarTodos() Flow~List~DatoGatoEntity~~
  +insertarTodos(datos: List~DatoGatoEntity~)
}

class ClimaActual {
  +hora: String
  +temperatura: Double
  +humedad: Int
  +viento: Double
  +unidadTemperatura: String
  +unidadViento: String
}
class Raza {
  +nombre: String
  +subrazas: List~String~
  +tieneSubrazas() Boolean
}
class DatoGato {
  +texto: String
  +longitud: Int
}

ClimaViewModel --> ClimaUiState
MascotasViewModel --> MascotasUiState
ClimaViewModel --> ClimaRepository
MascotasViewModel --> RazasRepository
MascotasViewModel --> DatosGatoRepository

ClimaRepositoryImpl ..|> ClimaRepository
RazasRepositoryImpl ..|> RazasRepository
DatosGatoRepositoryImpl ..|> DatosGatoRepository

ClimaRepositoryImpl --> OpenMeteoApiService : DS remota
ClimaRepositoryImpl --> ClimaDao : DS local
RazasRepositoryImpl --> DogApiService : DS remota
RazasRepositoryImpl --> RazaDao : DS local
RazasRepositoryImpl --> FavoritoRazaDao : DS local
DatosGatoRepositoryImpl --> CatFactsApiService : DS remota
DatosGatoRepositoryImpl --> DatoGatoDao : DS local

ClimaRepository ..> ClimaActual
RazasRepository ..> Raza
DatosGatoRepository ..> DatoGato
```

### Base de datos (Room · `naturaleza.db`, versión 1)

![Diagrama de base de datos](docs/diagrama_base_datos.png)

Fuente PlantUML: [docs/diagrama_base_datos.puml](docs/diagrama_base_datos.puml)

```mermaid
erDiagram
    clima_cache {
        INTEGER id PK "siempre 1"
        TEXT hora
        REAL temperatura
        INTEGER humedad
        REAL viento
        TEXT unidadTemperatura
        TEXT unidadViento
        INTEGER guardadoEn
    }
    razas_cache {
        TEXT nombre PK
        TEXT subrazas "separadas por coma"
    }
    favoritos_razas {
        TEXT nombre PK
        INTEGER agregadoEn
    }
    datos_gato_cache {
        TEXT texto PK
        INTEGER longitud
    }
    razas_cache ||--o| favoritos_razas : "favorito de"
```

| Tabla | Para qué sirve |
|-------|----------------|
| `clima_cache` | Una sola fila (`id = 1`) con el último clima; se reemplaza al actualizar |
| `razas_cache` | Una fila por raza; subrazas separadas por coma |
| `favoritos_razas` | Razas marcadas con ❤; **nunca se borran** al actualizar |
| `datos_gato_cache` | Los 10 datos curiosos de gatos |

---

## Base de datos y modo sin internet (offline-first)

La app usa **Room** (`naturaleza.db`, versión 1) como **caché**:

1. **La pantalla siempre lee de Room.** Los DAO devuelven `Flow`, así que cuando una tabla cambia, la pantalla
   se actualiza sola.
2. **Actualizar** (o Reintentar) llama a la API mediante `llamarApi { }` y, si responde bien, **guarda en Room**
   (`OnConflictStrategy.REPLACE`).
3. **Si la API falla** (por ejemplo, sin internet), Room no se toca: los datos guardados **se siguen viendo** y el
   error aparece en un aviso abajo, con el botón "Reintentar".
4. **Al abrir la app**, si Room ya tiene datos, **no** se llama a la API.
5. **Los favoritos** (❤) están en su propia tabla, `favoritos_razas`, y **nunca se borran** al actualizar las razas.

| Capa | Clases |
|------|--------|
| Entidades (`data/local/Entidades.kt`) | `ClimaEntity`, `RazaEntity`, `FavoritoRazaEntity`, `DatoGatoEntity` |
| DAO (`data/local/Daos.kt`) | `ClimaDao`, `RazaDao`, `FavoritoRazaDao`, `DatoGatoDao` (lecturas con `Flow`, escrituras con `suspend`) |
| Base de datos (`data/local/AppDatabase.kt`) | `AppDatabase.obtener(context)`: *singleton* con `@Volatile` y `synchronized` |
| ViewModels | `ClimaViewModel` y `MascotasViewModel` son `AndroidViewModel` (necesitan el `Context` para abrir Room) |

### Cómo probar sin internet

1. Con internet, abre la app y entra a **Clima** y a **Mascotas** (Perros y Gatos) para que se descarguen los datos.
2. Marca **2 razas** con ❤.
3. Activa el **modo avión** en el emulador o el celular.
4. **Cierra la app por completo** (desde "Recientes") y vuelve a abrirla.
5. Deberías ver el clima, las razas (con tus 2 favoritas todavía marcadas) y los datos de gatos.
6. Toca **Actualizar**: aparece el aviso "No se pudo conectar. Revisa tu conexión a internet." y los datos siguen visibles.
7. En Android Studio, **App Inspection → Database Inspector** muestra las 4 tablas de `naturaleza.db`.

---

## Registro de uso de IA

Todos los prompts usados y las decisiones tomadas están en **[docs/prompts.md](docs/prompts.md)**.
