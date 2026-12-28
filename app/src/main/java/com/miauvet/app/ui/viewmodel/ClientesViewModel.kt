package com.miauvet.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miauvet.app.data.repository.ClienteRepository
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.Cliente
import com.miauvet.app.domain.validation.FieldValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClientesUiState(
    val items: List<Cliente> = emptyList(),
    val selectedCliente: Cliente? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val savedSuccessfully: Boolean = false
)

class ClientesViewModel(private val repository: ClienteRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ClientesUiState())
    val uiState: StateFlow<ClientesUiState> = _uiState.asStateFlow()

    fun cargarClientes() {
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

    fun cargarCliente(id: Int) {
        _uiState.update { it.copy(isLoading = true, selectedCliente = null) }
        viewModelScope.launch {
            when (val result = repository.obtenerPorId(id)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(selectedCliente = result.data, isLoading = false)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
            }
        }
    }

    fun registrar(nombres: String, apellidos: String, dni: String, telefono: String, direccion: String) {
        val nom = nombres.trim()
        val ape = apellidos.trim()
        val doc = dni.trim()
        val tel = telefono.trim()
        val dir = direccion.trim()

        if (nom.isEmpty() || ape.isEmpty() || doc.isEmpty() || tel.isEmpty() || dir.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Por favor, llena todos los campos") }
            return
        }
        if (!FieldValidators.isValidDni(doc)) {
            _uiState.update { it.copy(errorMessage = "DNI/Cédula inválido (6 a 15 caracteres alfanuméricos)") }
            return
        }

        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.registrar(nom, ape, doc, tel, dir, fechaHoy)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "¡Dueño registrado exitosamente!"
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
        dni: String,
        telefono: String,
        direccion: String,
        fechaOriginal: String
    ) {
        val nom = nombres.trim()
        val ape = apellidos.trim()
        val doc = dni.trim()
        val tel = telefono.trim()
        val dir = direccion.trim()

        if (nom.isEmpty() || ape.isEmpty() || doc.isEmpty() || tel.isEmpty() || dir.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No puedes dejar datos en blanco") }
            return
        }
        if (!FieldValidators.isValidDni(doc)) {
            _uiState.update { it.copy(errorMessage = "DNI/Cédula inválido (6 a 15 caracteres alfanuméricos)") }
            return
        }

        val fecha = fechaOriginal.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.actualizar(id, nom, ape, doc, tel, dir, fecha)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "Datos actualizados"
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
                        it.copy(isLoading = false, successMessage = "Dueño eliminado correctamente")
                    }
                    cargarClientes()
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
