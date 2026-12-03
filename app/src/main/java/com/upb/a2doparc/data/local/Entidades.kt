package com.upb.a2doparc.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * Entidades de Room: cada clase es una TABLA y cada objeto es una FILA de esa tabla.
 */

/**
 * Tabla `clima_cache`: guarda **una sola fila** con el último clima.
 * Como el `id` siempre es 1, guardar otra vez reemplaza la fila anterior.
 *
 * @property guardadoEn momento en que se guardó (milisegundos desde 1970).
 */
@Entity(tableName = "clima_cache")
data class ClimaEntity(
    @PrimaryKey val id: Int = 1,
    val hora: String,
    val temperatura: Double,
    val humedad: Int,
    val viento: Double,
    val unidadTemperatura: String,
    val unidadViento: String,
    val guardadoEn: Long
)

/**
 * Tabla `razas_cache`: una fila por raza.
 *
 * @property subrazas subrazas separadas por coma (por ejemplo `"boston,english,french"`), porque Room no guarda
 * listas directamente. Si la raza no tiene subrazas, es un texto vacío.
 * @property nombreEs nombre en español; `null` mientras no se haya traducido (columna agregada en la versión 2).
 * @property subrazasEs subrazas en español separadas por coma, en el mismo orden; `null` si falta traducir.
 */
@Entity(tableName = "razas_cache")
data class RazaEntity(
    @PrimaryKey val nombre: String,
    val subrazas: String,
    val nombreEs: String? = null,
    val subrazasEs: String? = null
)

/**
 * Tabla `favoritos_razas`: razas que la persona marcó con ❤.
 * Son datos del usuario: **nunca se borran** al actualizar la caché de razas.
 *
 * @property agregadoEn momento en que se marcó como favorita (milisegundos).
 */
@Entity(tableName = "favoritos_razas")
data class FavoritoRazaEntity(
    @PrimaryKey val nombre: String,
    val agregadoEn: Long
)

/**
 * Tabla `datos_gato_cache`: los datos curiosos de gatos. El texto sirve de clave, así no se repite un dato.
 *
 * @property textoEs el dato en español; `null` mientras no se haya traducido (columna agregada en la versión 2).
 */
@Entity(tableName = "datos_gato_cache")
data class DatoGatoEntity(
    @PrimaryKey val texto: String,
    val longitud: Int,
    val textoEs: String? = null
)
