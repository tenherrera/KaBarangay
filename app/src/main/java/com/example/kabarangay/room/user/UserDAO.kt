package com.example.kabarangay.room.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email_address = :email LIMIT 1")
    suspend fun findUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE firebase_uid = :uid LIMIT 1")
    suspend fun findUserByFirebaseUid(uid: String): UserEntity?

    @Query("SELECT * FROM users WHERE email_address = :email OR mobile_number = :mobileNumber LIMIT 1")
    suspend fun findUserByEmailOrMobile(email: String, mobileNumber: String): UserEntity?

    @Query("SELECT * FROM users WHERE email_address = :identifier OR mobile_number = :identifier LIMIT 1")
    suspend fun findUserByIdentifier(identifier: String): UserEntity?
}
