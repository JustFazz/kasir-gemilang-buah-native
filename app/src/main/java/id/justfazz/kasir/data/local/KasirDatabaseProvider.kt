package id.justfazz.kasir.data.local

import android.content.Context
import androidx.room.Room

object KasirDatabaseProvider {
    @Volatile
    private var instance: KasirDatabase? = null

    fun get(context: Context): KasirDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                KasirDatabase::class.java,
                "kasir-gemilang-buah.db"
            ).build().also { instance = it }
        }
}
