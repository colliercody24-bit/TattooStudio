package com.tattoostudio.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "appointments",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tattoo::class,
            parentColumns = ["id"],
            childColumns = ["tattooId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("customerId"), Index("tattooId")]
)
data class Appointment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long,
    val tattooId: Long? = null,
    val dateTime: Long,
    val durationMinutes: Int = 60,
    val status: String = "scheduled", // scheduled, confirmed, completed, cancelled
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
