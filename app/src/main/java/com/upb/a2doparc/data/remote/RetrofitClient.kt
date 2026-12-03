package com.upb.a2doparc.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Único lugar donde se crean los servicios de Retrofit de las 3 APIs.
 *
 * Es un `object`, así que existe una sola copia en toda la app. Cada API tiene su propia URL base
 * (todas terminan en `/`, como exige Retrofit) y cada servicio se crea **solo la primera vez que se usa** (`by lazy`).
 */
object RetrofitClient {

    private const val BASE_URL_OPEN_METEO = "https://api.open-meteo.com/v1/"
    private const val BASE_URL_DOG = "https://dog.ceo/api/"
    private const val BASE_URL_CAT = "https://catfact.ninja/"

    /**
     * Cliente HTTP compartido por las 3 APIs:
     * - espera como máximo 15 segundos para conectarse y para leer la respuesta;
     * - muestra en Logcat cada petición y su JSON (nivel `BODY`), útil para revisar los datos.
     */
    private val clienteHttp: OkHttpClient by lazy {
        val registro = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(registro)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Crea un [Retrofit] para una URL base, con Gson para convertir el JSON en DTO.
     */
    private fun crearRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    /** Servicio de Open-Meteo (clima de La Paz). */
    val openMeteoApi: OpenMeteoApiService by lazy {
        crearRetrofit(BASE_URL_OPEN_METEO).create(OpenMeteoApiService::class.java)
    }

    /** Servicio de Dog CEO (razas y subrazas de perros). */
    val dogApi: DogApiService by lazy {
        crearRetrofit(BASE_URL_DOG).create(DogApiService::class.java)
    }

    /** Servicio de Cat Facts (datos curiosos sobre gatos). */
    val catApi: CatFactsApiService by lazy {
        crearRetrofit(BASE_URL_CAT).create(CatFactsApiService::class.java)
    }
}
