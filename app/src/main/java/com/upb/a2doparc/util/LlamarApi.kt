package com.upb.a2doparc.util

import com.google.gson.JsonParseException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/**
 * Ejecuta una llamada a una API de forma segura y devuelve un [Resultado] en lugar de lanzar errores.
 *
 * Uso desde un repositorio:
 * ```
 * val resultado = llamarApi { api.obtenerRazas() }
 * ```
 *
 * Qué pasa en cada caso:
 * - Si la llamada funciona, devuelve [Resultado.Exito] con los datos.
 * - [IOException]: no hay internet o no se pudo llegar al servidor; devuelve [Resultado.Error].
 * - [HttpException]: el servidor respondió con un código de error (404, 500…); devuelve [Resultado.Error].
 * - [JsonParseException]: el servidor respondió, pero el JSON no tiene la forma esperada (Gson no pudo
 *   convertirlo al DTO); devuelve [Resultado.Error] en vez de cerrar la app.
 * - [CancellationException]: la corrutina se canceló (por ejemplo, se cerró la pantalla). **Se vuelve a lanzar**,
 *   porque si se atrapara, la corrutina seguiría trabajando cuando ya nadie espera el resultado.
 *
 * @param bloque la llamada a la API (una función `suspend`).
 * @return [Resultado.Exito] con los datos o [Resultado.Error] con un mensaje en español.
 */
suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> {
    return try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Resultado.Error("No se pudo conectar. Revisa tu conexión a internet.")
    } catch (e: HttpException) {
        Resultado.Error("El servidor respondió con un error (código ${e.code()}).")
    } catch (e: JsonParseException) {
        Resultado.Error("El servidor envió datos con un formato inesperado.")
    }
}
