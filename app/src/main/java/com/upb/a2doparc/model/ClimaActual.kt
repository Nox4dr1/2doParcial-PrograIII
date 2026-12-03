package com.upb.a2doparc.model

/**
 * El clima actual de La Paz, con nombres en español y listo para mostrarse.
 *
 * @property hora fecha y hora de la medición tal como la da la API (por ejemplo `"2026-12-03T08:00"`).
 * @property temperatura temperatura del aire.
 * @property humedad humedad relativa, en porcentaje.
 * @property viento velocidad del viento.
 * @property unidadTemperatura unidad de la temperatura (por ejemplo `"°C"`).
 * @property unidadViento unidad del viento (por ejemplo `"km/h"`).
 * @property guardadoEn momento en que se guardó en Room (milisegundos desde 1970), o `null` si el dato
 * todavía no pasó por la base de datos. Sirve para saber si el clima está viejo y para mostrar
 * «Actualizado hace X min».
 */
data class ClimaActual(
    val hora: String,
    val temperatura: Double,
    val humedad: Int,
    val viento: Double,
    val unidadTemperatura: String,
    val unidadViento: String,
    val guardadoEn: Long? = null
)
