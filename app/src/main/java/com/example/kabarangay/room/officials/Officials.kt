package com.example.kabarangay.room.officials

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "officials")
data class OfficialsEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val position: String,
    val contact: String,
    val email: String,
    val address: String,
    val responsibilities: String,
    val photoUri: String? = null,
    val imageResId: Int? = null // For initial hardcoded drawable resources
)
