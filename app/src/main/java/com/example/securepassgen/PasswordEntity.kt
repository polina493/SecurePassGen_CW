package com.example.securepassgen

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passwords")
data class PasswordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceName: String, // Назва сервісу
    val username: String,    // Логін
    val password: String,    // Пароль
    val timestamp: Long = System.currentTimeMillis() // Час створення
)