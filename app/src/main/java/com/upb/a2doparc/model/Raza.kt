package com.upb.a2doparc.model

/**
 * Una raza de perro con sus subrazas.
 *
 * @property nombre nombre de la raza (en minúsculas, como lo da la API; por ejemplo `"bulldog"`).
 * Es la clave de la raza: con él se guardan los favoritos.
 * @property subrazas lista de subrazas (por ejemplo `["boston", "english", "french"]`); puede estar vacía.
 * @property nombreEs nombre en español, o `null` si todavía no se tradujo.
 * @property subrazasEs subrazas en español, en el mismo orden que [subrazas], o `null` si todavía no se tradujeron.
 */
data class Raza(
    val nombre: String,
    val subrazas: List<String>,
    val nombreEs: String? = null,
    val subrazasEs: List<String>? = null
) {
    /**
     * Indica si la raza tiene al menos una subraza. La pantalla lo usa para mostrar los chips
     * o el texto "Sin subrazas".
     */
    fun tieneSubrazas(): Boolean = subrazas.isNotEmpty()
}
