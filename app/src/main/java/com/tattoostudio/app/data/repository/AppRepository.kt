package com.tattoostudio.app.data.repository

import com.tattoostudio.app.data.db.AppDatabase
import com.tattoostudio.app.data.db.entities.Appointment
import com.tattoostudio.app.data.db.entities.Customer
import com.tattoostudio.app.data.db.entities.Tattoo
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    // --- Customers ---
    val allCustomers: Flow<List<Customer>> = db.customerDao().getAllCustomers()

    suspend fun getCustomer(id: Long): Customer? = db.customerDao().getCustomerById(id)
    suspend fun addCustomer(customer: Customer): Long = db.customerDao().insertCustomer(customer)
    suspend fun updateCustomer(customer: Customer) = db.customerDao().updateCustomer(customer)
    suspend fun deleteCustomer(customer: Customer) = db.customerDao().deleteCustomer(customer)
    fun searchCustomers(query: String): Flow<List<Customer>> = db.customerDao().searchCustomers(query)

    // --- Tattoos ---
    fun tattoosForCustomer(customerId: Long): Flow<List<Tattoo>> =
        db.tattooDao().getTattoosForCustomer(customerId)

    suspend fun getTattoo(id: Long): Tattoo? = db.tattooDao().getTattooById(id)
    suspend fun addTattoo(tattoo: Tattoo): Long = db.tattooDao().insertTattoo(tattoo)
    suspend fun updateTattoo(tattoo: Tattoo) = db.tattooDao().updateTattoo(tattoo)
    suspend fun deleteTattoo(tattoo: Tattoo) = db.tattooDao().deleteTattoo(tattoo)

    // --- Appointments ---
    fun appointmentsForCustomer(customerId: Long): Flow<List<Appointment>> =
        db.appointmentDao().getAppointmentsForCustomer(customerId)

    val allUpcomingAppointments: Flow<List<Appointment>> =
        db.appointmentDao().getAllUpcomingAppointments()

    suspend fun addAppointment(appointment: Appointment): Long =
        db.appointmentDao().insertAppointment(appointment)

    suspend fun updateAppointment(appointment: Appointment) =
        db.appointmentDao().updateAppointment(appointment)

    suspend fun deleteAppointment(appointment: Appointment) =
        db.appointmentDao().deleteAppointment(appointment)
}
