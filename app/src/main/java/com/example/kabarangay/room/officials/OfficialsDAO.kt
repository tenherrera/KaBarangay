package com.example.kabarangay.room.officials

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface OfficialsDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOfficial(official: OfficialsEntity)

    @Query("SELECT * FROM officials WHERE id = :officialId")
    suspend fun getOfficialById(officialId: Int): OfficialsEntity?

    @Query("SELECT * FROM officials ORDER BY id ASC")
    fun getAllOfficials(): LiveData<List<OfficialsEntity>>

    @Update
    suspend fun updateOfficial(official: OfficialsEntity)

    @Delete
    suspend fun deleteOfficial(official: OfficialsEntity)

    @Query("DELETE FROM officials")
    suspend fun deleteAllOfficials()

    @Query("SELECT COUNT(*) FROM officials")
    suspend fun getCount(): Int
}
