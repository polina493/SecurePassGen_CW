package com.example.securepassgen

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PasswordDao {
    // Вставка нового пароля
    @Insert
    suspend fun insert(password: PasswordEntity)

    // Отримання всіх паролів
    @Query("SELECT * FROM passwords ORDER BY timestamp DESC")
    fun getAllPasswords(): Flow<List<PasswordEntity>>

    // Видалення
    @Delete
    suspend fun delete(password: PasswordEntity)
}