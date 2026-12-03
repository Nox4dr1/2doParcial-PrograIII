package com.upb.a2doparc.data

import com.upb.a2doparc.data.local.ClimaEntity
import com.upb.a2doparc.data.local.DatoGatoEntity
import com.upb.a2doparc.data.local.RazaEntity
import com.upb.a2doparc.data.remote.dto.ClimaResponseDto
import com.upb.a2doparc.data.remote.dto.DatoGatoDto
import com.upb.a2doparc.data.remote.dto.RazasResponseDto
import com.upb.a2doparc.model.ClimaActual
import com.upb.a2doparc.model.DatoGato
import com.upb.a2doparc.model.Raza

/*
 * Mapeadores: funciones de extensión que "traducen" un objeto de una forma a otra.
 * Una función de extensión se escribe como `Tipo.funcion()` y se usa como si fuera parte del tipo:
 *     val clima = respuestaDto.aModelo()
 *
 * Caminos:
 *   - Checkpoint 2:  DTO → modelo                 (aModelo / aModelos)
 *   - Checkpoint 3:  DTO → Entity (para guardar)  y  Entity → modelo (para mostrar)
 */

/** Separador usado para guardar la lista de subrazas como un solo texto. */
private const val SEPARADOR = ","

// ---------- DTO → modelo ----------

/**
 * Convierte la respuesta de Open-Meteo en un [ClimaActual]. Junta los valores (`current`) con sus unidades
 * (`current_units`).
 */
fun ClimaResponseDto.aModelo(): ClimaActual = ClimaActual(
    hora = current.time,
    temperatura = current.temperature2m,
    humedad = current.relativeHumidity2m,
    viento = current.windSpeed10m,
    unidadTemperatura = currentUnits.temperature2m,
    unidadViento = currentUnits.windSpeed10m
)

/**
 * Convierte el mapa `message` de Dog CEO (raza → subrazas) en una lista de [Raza] ordenada alfabéticamente.
 */
fun RazasResponseDto.aModelos(): List<Raza> =
    message
        .map { (nombre, subrazas) -> Raza(nombre = nombre, subrazas = subrazas) }
        .sortedBy { it.nombre }

/**
 * Convierte un dato de Cat Facts en un [DatoGato].
 */
fun DatoGatoDto.aModelo(): DatoGato = DatoGato(texto = fact, longitud = length)

// ---------- DTO → Entity (para guardar en Room) ----------

/** Convierte la respuesta de Open-Meteo en la fila única (id = 1) de `clima_cache`, con la hora de guardado. */
fun ClimaResponseDto.aEntidad(): ClimaEntity = ClimaEntity(
    id = 1,
    hora = current.time,
    temperatura = current.temperature2m,
    humedad = current.relativeHumidity2m,
    viento = current.windSpeed10m,
    unidadTemperatura = currentUnits.temperature2m,
    unidadViento = currentUnits.windSpeed10m,
    guardadoEn = System.currentTimeMillis()
)

/** Convierte el mapa de razas en filas de `razas_cache`; las subrazas se unen con comas. */
fun RazasResponseDto.aEntidades(): List<RazaEntity> =
    message.map { (nombre, subrazas) ->
        RazaEntity(nombre = nombre, subrazas = unirLista(subrazas))
    }

/** Convierte un dato de Cat Facts en una fila de `datos_gato_cache`. */
fun DatoGatoDto.aEntidad(): DatoGatoEntity = DatoGatoEntity(texto = fact, longitud = length)

// ---------- Entity → modelo (para mostrar) ----------

/** Convierte la fila de `clima_cache` en un [ClimaActual], incluida la hora en que se guardó. */
fun ClimaEntity.aModelo(): ClimaActual = ClimaActual(
    hora = hora,
    temperatura = temperatura,
    humedad = humedad,
    viento = viento,
    unidadTemperatura = unidadTemperatura,
    unidadViento = unidadViento,
    guardadoEn = guardadoEn
)

/** Convierte una fila de `razas_cache` en una [Raza]; separa el texto de subrazas (y descarta vacíos). */
fun RazaEntity.aModelo(): Raza = Raza(
    nombre = nombre,
    subrazas = separarLista(subrazas),
    nombreEs = nombreEs,
    subrazasEs = subrazasEs?.let { separarLista(it) }
)

/** Convierte una fila de `datos_gato_cache` en un [DatoGato]. */
fun DatoGatoEntity.aModelo(): DatoGato = DatoGato(texto = texto, longitud = longitud, textoEs = textoEs)

// ---------- Listas guardadas como texto ----------

/** Une una lista en un solo texto separado por comas (así se guarda en Room). */
fun unirLista(lista: List<String>): String = lista.joinToString(SEPARADOR)

/** Separa un texto guardado con comas y descarta los vacíos. */
fun separarLista(texto: String): List<String> = texto.split(SEPARADOR).filter { it.isNotBlank() }
