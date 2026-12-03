package com.upb.a2doparc.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/*
 * DAO (Data Access Object): las consultas a cada tabla.
 * - Las LECTURAS devuelven Flow y NO son suspend: Room avisa sola cada vez que la tabla cambia.
 * - Las ESCRITURAS son suspend: se ejecutan fuera del hilo principal sin congelar la pantalla.
 * - OnConflictStrategy.REPLACE: si ya existe una fila con la misma clave, se reemplaza.
 */

/** Consultas a `clima_cache`. */
@Dao
interface ClimaDao {

    /** Último clima guardado, o `null` si la tabla está vacía. */
    @Query("SELECT * FROM clima_cache WHERE id = 1")
    fun observar(): Flow<ClimaEntity?>

    /** Guarda el clima reemplazando la fila anterior (id = 1). */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(clima: ClimaEntity)
}

/** Consultas a `razas_cache`. */
@Dao
interface RazaDao {

    /** Todas las razas en orden alfabético. */
    @Query("SELECT * FROM razas_cache ORDER BY nombre")
    fun observarTodas(): Flow<List<RazaEntity>>

    /** Guarda (o reemplaza) varias razas. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(razas: List<RazaEntity>)

    /** Todas las razas guardadas, una sola vez (sin quedarse escuchando). */
    @Query("SELECT * FROM razas_cache")
    suspend fun obtenerTodas(): List<RazaEntity>

    /** Razas a las que todavía les falta la traducción del nombre o de las subrazas. */
    @Query("SELECT * FROM razas_cache WHERE nombreEs IS NULL OR (subrazas != '' AND subrazasEs IS NULL)")
    suspend fun obtenerSinTraducir(): List<RazaEntity>

    /** Guarda la traducción de una raza sin tocar el resto de la fila. */
    @Query("UPDATE razas_cache SET nombreEs = :nombreEs, subrazasEs = :subrazasEs WHERE nombre = :nombre")
    suspend fun guardarTraduccion(nombre: String, nombreEs: String, subrazasEs: String?)
}

/** Consultas a `favoritos_razas`. */
@Dao
interface FavoritoRazaDao {

    /** Nombres de las razas favoritas. */
    @Query("SELECT nombre FROM favoritos_razas ORDER BY nombre")
    fun observarNombres(): Flow<List<String>>

    /** Marca una raza como favorita. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoRazaEntity)

    /** Quita una raza de favoritas. */
    @Query("DELETE FROM favoritos_razas WHERE nombre = :nombre")
    suspend fun eliminar(nombre: String)
}

/** Consultas a `datos_gato_cache`. */
@Dao
interface DatoGatoDao {

    /** Todos los datos de gatos guardados. */
    @Query("SELECT * FROM datos_gato_cache")
    fun observarTodos(): Flow<List<DatoGatoEntity>>

    /** Guarda (o reemplaza) varios datos. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(datos: List<DatoGatoEntity>)

    /** Todos los datos guardados, una sola vez (sin quedarse escuchando). */
    @Query("SELECT * FROM datos_gato_cache")
    suspend fun obtenerTodos(): List<DatoGatoEntity>

    /** Datos que todavía no tienen traducción. */
    @Query("SELECT * FROM datos_gato_cache WHERE textoEs IS NULL")
    suspend fun obtenerSinTraducir(): List<DatoGatoEntity>

    /** Guarda la traducción de un dato sin tocar el resto de la fila. */
    @Query("UPDATE datos_gato_cache SET textoEs = :textoEs WHERE texto = :texto")
    suspend fun guardarTraduccion(texto: String, textoEs: String)
}
