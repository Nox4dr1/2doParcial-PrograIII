package com.upb.a2doparc.data.traduccion

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * [Traductor] que usa **ML Kit Translation**: traduce dentro del teléfono, sin enviar textos a un servidor.
 *
 * - La primera vez descarga el modelo inglés → español (unos 30 MB); para eso necesita internet.
 * - Después funciona **sin conexión**.
 * - Es un `object` (una sola instancia en toda la app): el modelo se carga una vez y se comparte.
 */
object TraductorMlKit : Traductor {

    private val cliente = Translation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.ENGLISH)
            .setTargetLanguage(TranslateLanguage.SPANISH)
            .build()
    )

    /** `true` cuando el modelo ya está en el teléfono. */
    @Volatile
    private var modeloListo = false

    /** Evita que dos corrutinas descarguen el modelo al mismo tiempo. */
    private val candado = Mutex()

    override suspend fun traducir(texto: String): String? {
        if (texto.isBlank()) return texto
        return try {
            asegurarModelo()
            cliente.translate(texto).esperar()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null // sin modelo y sin internet, u otro problema: se muestra el original
        }
    }

    /** Descarga el modelo si todavía no está (no hace nada si ya está descargado). */
    private suspend fun asegurarModelo() {
        if (modeloListo) return
        candado.withLock {
            if (!modeloListo) {
                cliente.downloadModelIfNeeded(DownloadConditions.Builder().build()).esperar()
                modeloListo = true
            }
        }
    }
}

/**
 * Convierte una `Task` de Google Play Services (que avisa con *listeners*) en una función `suspend`:
 * la corrutina se pausa hasta que la tarea termina, sin bloquear el hilo.
 */
private suspend fun <T> Task<T>.esperar(): T = suspendCancellableCoroutine { continuacion ->
    addOnSuccessListener { resultado -> continuacion.resume(resultado) }
    addOnFailureListener { error -> continuacion.resumeWithException(error) }
    addOnCanceledListener { continuacion.cancel() }
}
