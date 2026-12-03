package com.upb.a2doparc.data.remote

import com.upb.a2doparc.data.remote.dto.DatosGatoResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Servicio de Retrofit para Cat Facts. La URL base es `https://catfact.ninja/`.
 */
interface CatFactsApiService {

    /**
     * Pide datos curiosos sobre gatos (`facts?limit=10`).
     *
     * @param limite cuántos datos se piden; por defecto 10.
     * @return la respuesta de la API como [DatosGatoResponseDto].
     */
    @GET("facts")
    suspend fun obtenerDatos(@Query("limit") limite: Int = 10): DatosGatoResponseDto
}
