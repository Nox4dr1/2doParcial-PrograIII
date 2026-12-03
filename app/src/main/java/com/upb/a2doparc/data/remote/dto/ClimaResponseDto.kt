package com.upb.a2doparc.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Respuesta de Open-Meteo (`/v1/forecast`). Copia la forma del JSON; solo se leen los campos que la app necesita.
 *
 * Los nombres con guion bajo del JSON (`current_units`, `temperature_2m`…) se conectan con `@SerializedName`;
 * sin esa anotación Gson dejaría el campo en `null` sin avisar.
 *
 * @property timezone zona horaria de la respuesta, por ejemplo `"America/La_Paz"`.
 * @property currentUnits unidades de cada medición (°C, %, km/h).
 * @property current valores actuales del clima.
 */
data class ClimaResponseDto(
    @SerializedName("timezone") val timezone: String,
    @SerializedName("current_units") val currentUnits: UnidadesDto,
    @SerializedName("current") val current: ClimaActualDto
)

/**
 * Bloque `current_units` del JSON: la unidad de cada medición.
 *
 * @property temperature2m unidad de la temperatura, por ejemplo `"°C"`.
 * @property relativeHumidity2m unidad de la humedad, por ejemplo `"%"`.
 * @property windSpeed10m unidad del viento, por ejemplo `"km/h"`.
 */
data class UnidadesDto(
    @SerializedName("temperature_2m") val temperature2m: String,
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: String,
    @SerializedName("wind_speed_10m") val windSpeed10m: String
)

/**
 * Bloque `current` del JSON: los valores medidos.
 *
 * @property time fecha y hora de la medición, por ejemplo `"2026-12-03T08:00"`.
 * @property temperature2m temperatura a 2 m del suelo.
 * @property relativeHumidity2m humedad relativa a 2 m del suelo (número entero).
 * @property windSpeed10m velocidad del viento a 10 m del suelo.
 */
data class ClimaActualDto(
    @SerializedName("time") val time: String,
    @SerializedName("temperature_2m") val temperature2m: Double,
    @SerializedName("relative_humidity_2m") val relativeHumidity2m: Int,
    @SerializedName("wind_speed_10m") val windSpeed10m: Double
)
