package com.dailybits.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bits")
data class Bit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val mastered: Boolean = false,
    val reviewedAt: Long? = null
)

@Dao
interface BitDao {
    @Insert suspend fun insert(bit: Bit)
    @Query("SELECT * FROM bits ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Bit>>
    @Query("SELECT * FROM bits WHERE mastered = 0 ORDER BY createdAt ASC")
    fun observePending(): Flow<List<Bit>>
    @Query("UPDATE bits SET mastered = :mastered, reviewedAt = :reviewedAt WHERE id = :id")
    suspend fun setMastered(id: Long, mastered: Boolean, reviewedAt: Long?)
}

@Database(entities = [Bit::class], version = 1, exportSchema = false)
abstract class BitsDatabase : RoomDatabase() {
    abstract fun bitDao(): BitDao
    companion object {
        @Volatile private var INSTANCE: BitsDatabase? = null
        fun get(context: Context): BitsDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext, BitsDatabase::class.java, "daily-bits.db"
            ).build().also { INSTANCE = it }
        }
    }
}
