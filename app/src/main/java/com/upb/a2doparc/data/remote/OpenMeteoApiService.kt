package com.upb.a2doparc.data.remote

import com.upb.a2doparc.data.remote.dto.ClimaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Servicio de Retrofit para Open-Meteo. La URL base es `https://api.open-meteo.com/v1/`.
 */
interface OpenMeteoApiService {

    /**
     * Pide el clima actual. Los valores por defecto corresponden a La Paz, así basta con llamar `obtenerClima()`.
     *
     * URL final: `forecast?latitude=-16.5&longitude=-68.15&current=temperature_2m,...&timezone=America/La_Paz`
     *
     * @param latitud latitud del lugar.
     * @param longitud longitud del lugar.
     * @param actual mediciones que se piden, separadas por coma.
     * @param zonaHoraria zona horaria en la que se devuelve la hora.
     * @return la respuesta completa de la API como [ClimaResponseDto].
     */
    @GET("forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double = -16.5,
        @Query("longitude") longitud: Double = -68.15,
        @Query("current") actual: String = "temperature_2m,relative_humidity_2m,wind_speed_10m",
        @Query("timezone") zonaHoraria: String = "America/La_Paz"
    ): ClimaResponseDto
}
