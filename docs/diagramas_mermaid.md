## Diagrama de clases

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

## Base de datos (Room · naturaleza.db, versión 1)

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
