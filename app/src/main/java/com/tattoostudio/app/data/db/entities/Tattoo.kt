package com.tattoostudio.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tattoos",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId")]
)
data class Tattoo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val customerId: Long,
    val title: String,
    val description: String = "",
    val imageUri: String,
    val bodyPlacement: String = "",
    val style: String = "",
    val size: String = "",
    val status: String = "idea", // idea, stencil, in-progress, completed
    val createdAt: Long = System.currentTimeMillis()
)
