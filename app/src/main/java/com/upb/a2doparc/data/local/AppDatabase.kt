package com.upb.a2doparc.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos Room `naturaleza.db` (versión 2) con sus 4 tablas.
 * Entrega un DAO por tabla.
 *
 * Historial de versiones:
 * - 1: tablas iniciales (checkpoint 3).
 * - 2: columnas de traducción al español (`nombreEs`, `subrazasEs`, `textoEs`). Ver [MIGRACION_1_2].
 */
@Database(
    entities = [
        ClimaEntity::class,
        RazaEntity::class,
        FavoritoRazaEntity::class,
        DatoGatoEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun climaDao(): ClimaDao
    abstract fun razaDao(): RazaDao
    abstract fun favoritoRazaDao(): FavoritoRazaDao
    abstract fun datoGatoDao(): DatoGatoDao

    companion object {

        /**
         * Pasa de la versión 1 a la 2 **sin borrar nada**: solo agrega las columnas de traducción
         * (empiezan en `NULL` y se llenan después). Así los favoritos de la persona se conservan.
         */
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE razas_cache ADD COLUMN nombreEs TEXT")
                db.execSQL("ALTER TABLE razas_cache ADD COLUMN subrazasEs TEXT")
                db.execSQL("ALTER TABLE datos_gato_cache ADD COLUMN textoEs TEXT")
            }
        }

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
                )
                    .addMigrations(MIGRACION_1_2)
                    .build()
                    .also { instancia = it }
            }
    }
}
