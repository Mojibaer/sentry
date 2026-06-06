package com.example.sentry.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BreachCheckDao {

    @Query("SELECT * FROM breach_checks ORDER BY checkedAt DESC")
    fun observeAll(): Flow<List<BreachCheckEntity>>

    @Query("SELECT * FROM breach_checks WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): BreachCheckEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: BreachCheckEntity)

    @Query("DELETE FROM breach_checks WHERE email = :email")
    suspend fun deleteByEmail(email: String)

    @Query("DELETE FROM breach_checks")
    suspend fun clear()
}
