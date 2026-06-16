package com.streaming.sales.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.streaming.sales.data.database.dao.CategoriaDao
import com.streaming.sales.data.database.dao.ClienteDao
import com.streaming.sales.data.database.dao.VentaDao
import com.streaming.sales.data.database.entity.CategoriaEntity
import com.streaming.sales.data.database.entity.ClienteEntity
import com.streaming.sales.data.database.entity.VentaEntity

@Database(
    entities = [ClienteEntity::class, CategoriaEntity::class, VentaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun clienteDao(): ClienteDao
    abstract fun categoriaDao(): CategoriaDao
    abstract fun ventaDao(): VentaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "streaming_sales_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
