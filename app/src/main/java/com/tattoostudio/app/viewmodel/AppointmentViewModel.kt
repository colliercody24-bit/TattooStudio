package com.tattoostudio.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tattoostudio.app.data.db.entities.Appointment
import com.tattoostudio.app.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppointmentViewModel(private val repository: AppRepository) : ViewModel() {

    private val _currentCustomerId = MutableStateFlow(0L)

    val customerAppointments: StateFlow<List<Appointment>> = _currentCustomerId
        .flatMapLatest { id ->
            if (id > 0) repository.appointmentsForCustomer(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUpcomingAppointments: StateFlow<List<Appointment>> =
        repository.allUpcomingAppointments
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCustomerId(customerId: Long) {
        _currentCustomerId.value = customerId
    }

    fun saveAppointment(appointment: Appointment) {
        viewModelScope.launch {
            if (appointment.id == 0L) {
                repository.addAppointment(appointment)
            } else {
                repository.updateAppointment(appointment)
            }
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppointmentViewModel(repository) as T
        }
    }
}
