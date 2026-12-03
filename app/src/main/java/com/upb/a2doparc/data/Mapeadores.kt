package com.upb.a2doparc.data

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
 */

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
