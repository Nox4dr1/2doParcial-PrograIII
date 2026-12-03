package com.upb.a2doparc.data.remote

import com.upb.a2doparc.data.remote.dto.RazasResponseDto
import retrofit2.http.GET

/**
 * Servicio de Retrofit para Dog CEO. La URL base es `https://dog.ceo/api/`.
 */
interface DogApiService {

    /**
     * Pide el listado de todas las razas con sus subrazas (`breeds/list/all`).
     *
     * @return la respuesta de la API como [RazasResponseDto].
     */
    @GET("breeds/list/all")
    suspend fun obtenerRazas(): RazasResponseDto
}
