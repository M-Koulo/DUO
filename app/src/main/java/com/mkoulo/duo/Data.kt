package com.mkoulo.duo

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.security.SecureRandom

// La date est la clé primaire : un seul tirage double par jour.
@Entity data class Tirage(@PrimaryKey val jour: String, val heure: String, val ligne1: String, val ligne2: String) {
    fun numeros(l: String) = l.split(",").map { it.toInt() }
}
@Dao interface TirageDao {
    @Query("SELECT * FROM Tirage ORDER BY jour DESC") fun tous(): Flow<List<Tirage>>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun ajouter(t: Tirage)
}
@Database(entities = [Tirage::class], version = 1, exportSchema = false)
abstract class Base : RoomDatabase() {
    abstract fun dao(): TirageDao
    companion object {
        @Volatile private var i: Base? = null
        fun get(c: Context) = i ?: synchronized(this) {
            i ?: Room.databaseBuilder(c.applicationContext, Base::class.java, "duo.db").build().also { i = it }
        }
    }
}
object Generateur {
    private val alea = SecureRandom()
    fun ligne(): String = (1..90).toMutableList().also { it.shuffle(alea) }.take(5).joinToString(",")
}
