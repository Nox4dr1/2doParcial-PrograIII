package com.upb.a2doparc.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos Room `naturaleza.db` (versión 1) con sus 4 tablas.
 * Entrega un DAO por tabla.
 */
@Database(
    entities = [
        ClimaEntity::class,
        RazaEntity::class,
        FavoritoRazaEntity::class,
        DatoGatoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun climaDao(): ClimaDao
    abstract fun razaDao(): RazaDao
    abstract fun favoritoRazaDao(): FavoritoRazaDao
    abstract fun datoGatoDao(): DatoGatoDao

    companion object {

        /**
         * La única base de datos de la app (*singleton*).
         * `@Volatile`: todos los hilos ven siempre el valor más reciente de esta variable.
         */
        @Volatile
        private var instancia: AppDatabase? = null

        /**
         * Devuelve la base de datos; la crea solo la primera vez.
         * `synchronized` evita que dos hilos la creen al mismo tiempo.
         */
        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "naturaleza.db"
                ).build().also { instancia = it }
            }
    }
}
