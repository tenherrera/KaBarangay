package com.example.kabarangay.room.user

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "full_name") val fullName: String,
    @ColumnInfo(name = "email_address") val emailAddress: String,
    @ColumnInfo(name = "mobile_number") val mobileNumber: String,
    @ColumnInfo(name = "password") val password: String, // Local hash or Firebase UID
    @ColumnInfo(name = "role") val role: String = "RESIDENT",
    @ColumnInfo(name = "firebase_uid") val firebaseUid: String? = null
)
