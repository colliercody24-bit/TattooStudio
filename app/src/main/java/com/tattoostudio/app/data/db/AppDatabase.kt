package com.tattoostudio.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tattoostudio.app.data.db.dao.AppointmentDao
import com.tattoostudio.app.data.db.dao.CustomerDao
import com.tattoostudio.app.data.db.dao.TattooDao
import com.tattoostudio.app.data.db.entities.Appointment
import com.tattoostudio.app.data.db.entities.Customer
import com.tattoostudio.app.data.db.entities.Tattoo

@Database(
    entities = [Customer::class, Tattoo::class, Appointment::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun tattooDao(): TattooDao
    abstract fun appointmentDao(): AppointmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tattoo_studio_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
