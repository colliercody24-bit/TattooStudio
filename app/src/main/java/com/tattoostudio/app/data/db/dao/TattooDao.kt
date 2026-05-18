package com.tattoostudio.app.data.db.dao

import androidx.room.*
import com.tattoostudio.app.data.db.entities.Tattoo
import kotlinx.coroutines.flow.Flow

@Dao
interface TattooDao {
    @Query("SELECT * FROM tattoos WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getTattoosForCustomer(customerId: Long): Flow<List<Tattoo>>

    @Query("SELECT * FROM tattoos WHERE id = :id")
    suspend fun getTattooById(id: Long): Tattoo?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTattoo(tattoo: Tattoo): Long

    @Update
    suspend fun updateTattoo(tattoo: Tattoo)

    @Delete
    suspend fun deleteTattoo(tattoo: Tattoo)

    @Query("SELECT * FROM tattoos ORDER BY createdAt DESC")
    fun getAllTattoos(): Flow<List<Tattoo>>
}
