package com.miauvet.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miauvet.app.data.repository.VeterinarioRepository
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.Veterinario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VeterinariosUiState(
    val items: List<Veterinario> = emptyList(),
    val selectedVeterinario: Veterinario? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val savedSuccessfully: Boolean = false
)

class VeterinariosViewModel(private val repository: VeterinarioRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(VeterinariosUiState())
    val uiState: StateFlow<VeterinariosUiState> = _uiState.asStateFlow()

    fun cargarVeterinarios() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = repository.listar()) {
                is AppResult.Success -> _uiState.update {
                    it.copy(items = result.data, isLoading = false)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun cargarVeterinario(id: Int) {
        _uiState.update { it.copy(isLoading = true, selectedVeterinario = null) }
        viewModelScope.launch {
            when (val result = repository.obtenerPorId(id)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(selectedVeterinario = result.data, isLoading = false)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun registrar(nombres: String, apellidos: String, especialidad: String, estado: String) {
        val nom = nombres.trim()
        val ape = apellidos.trim()
        val esp = especialidad.trim()

        if (nom.isEmpty() || ape.isEmpty() || esp.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Completa todos los datos") }
            return
        }

        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.registrar(nom, ape, esp, estado, fechaHoy)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "¡Veterinario registrado!"
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun actualizar(
        id: Int,
        nombres: String,
        apellidos: String,
        especialidad: String,
        estado: String,
        fechaOriginal: String
    ) {
        val nom = nombres.trim()
        val ape = apellidos.trim()
        val esp = especialidad.trim()

        if (nom.isEmpty() || ape.isEmpty() || esp.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Completa todos los campos") }
            return
        }

        val fecha = fechaOriginal.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.actualizar(id, nom, ape, esp, estado, fecha)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "Actualizado correctamente"
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun eliminar(id: Int) {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = repository.eliminar(id)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, successMessage = "Veterinario eliminado")
                    }
                    cargarVeterinarios()
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun consumirEventos() {
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null, savedSuccessfully = false)
        }
    }
}
