package com.tattoostudio.app.data.db.dao

import androidx.room.*
import com.tattoostudio.app.data.db.entities.Appointment
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments WHERE customerId = :customerId ORDER BY dateTime ASC")
    fun getAppointmentsForCustomer(customerId: Long): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments ORDER BY dateTime ASC")
    fun getAllUpcomingAppointments(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getAppointmentById(id: Long): Appointment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment): Long

    @Update
    suspend fun updateAppointment(appointment: Appointment)

    @Delete
    suspend fun deleteAppointment(appointment: Appointment)
}
