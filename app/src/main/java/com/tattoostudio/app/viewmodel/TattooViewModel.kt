package com.tattoostudio.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.tattoostudio.app.data.db.entities.Tattoo
import com.tattoostudio.app.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TattooViewModel(private val repository: AppRepository) : ViewModel() {

    private val _currentCustomerId = MutableStateFlow(0L)

    val tattoos: StateFlow<List<Tattoo>> = _currentCustomerId
        .flatMapLatest { id ->
            if (id > 0) repository.tattoosForCustomer(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCustomerId(customerId: Long) {
        _currentCustomerId.value = customerId
    }

    fun saveTattoo(tattoo: Tattoo) {
        viewModelScope.launch {
            if (tattoo.id == 0L) {
                repository.addTattoo(tattoo)
            } else {
                repository.updateTattoo(tattoo)
            }
        }
    }

    fun deleteTattoo(tattoo: Tattoo) {
        viewModelScope.launch {
            repository.deleteTattoo(tattoo)
        }
    }

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TattooViewModel(repository) as T
        }
    }
}
