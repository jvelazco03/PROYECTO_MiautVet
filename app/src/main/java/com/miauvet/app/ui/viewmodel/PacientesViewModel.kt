package com.miauvet.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miauvet.app.data.repository.PacienteRepository
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.Paciente
import com.miauvet.app.domain.validation.FieldValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PacientesUiState(
    val items: List<Paciente> = emptyList(),
    val opcionesClientes: List<Pair<Int, String>> = emptyList(),
    val selectedPaciente: Paciente? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val savedSuccessfully: Boolean = false
)

class PacientesViewModel(private val repository: PacienteRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(PacientesUiState())
    val uiState: StateFlow<PacientesUiState> = _uiState.asStateFlow()

    fun cargarPacientes() {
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

    fun cargarOpcionesClientes() {
        viewModelScope.launch {
            when (val result = repository.listarOpcionesClientes()) {
                is AppResult.Success -> _uiState.update { it.copy(opcionesClientes = result.data) }
                is AppResult.Error -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun cargarPacienteParaEdicion(id: Int) {
        _uiState.update { it.copy(isLoading = true, selectedPaciente = null) }
        viewModelScope.launch {
            val opcionesResult = repository.listarOpcionesClientes()
            val opciones = when (opcionesResult) {
                is AppResult.Success -> opcionesResult.data
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = opcionesResult.message) }
                    return@launch
                }
            }
            when (val pacienteResult = repository.obtenerPorId(id)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        opcionesClientes = opciones,
                        selectedPaciente = pacienteResult.data,
                        isLoading = false
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(
                        opcionesClientes = opciones,
                        isLoading = false,
                        errorMessage = pacienteResult.message
                    )
                }
            }
        }
    }

    fun registrar(nombre: String, raza: String, edadRaw: String, pesoRaw: String, idCliente: Int) {
        val nom = nombre.trim()
        val raz = raza.trim()

        if (nom.isEmpty() || raz.isEmpty() || edadRaw.trim().isEmpty() || pesoRaw.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Completa todos los campos") }
            return
        }
        val edad = FieldValidators.parsePositiveInt(edadRaw, allowZero = true)
        if (edad == null) {
            _uiState.update { it.copy(errorMessage = "Ingresa una edad válida (0 a ${FieldValidators.MAX_PET_AGE_YEARS} años)") }
            return
        }
        val peso = FieldValidators.parsePositiveDouble(pesoRaw, allowZero = false)
        if (peso == null) {
            _uiState.update { it.copy(errorMessage = "Ingresa un peso válido mayor a 0") }
            return
        }
        if (idCliente <= 0) {
            _uiState.update { it.copy(errorMessage = "Selecciona un dueño válido") }
            return
        }

        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.registrar(nom, raz, edad, peso, idCliente, fechaHoy)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "¡Paciente registrado!"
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
        nombre: String,
        raza: String,
        edadRaw: String,
        pesoRaw: String,
        idCliente: Int,
        fechaOriginal: String
    ) {
        val nom = nombre.trim()
        val raz = raza.trim()

        if (nom.isEmpty() || raz.isEmpty() || edadRaw.trim().isEmpty() || pesoRaw.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No dejes campos vacíos") }
            return
        }
        val edad = FieldValidators.parsePositiveInt(edadRaw, allowZero = true)
        if (edad == null) {
            _uiState.update { it.copy(errorMessage = "Ingresa una edad válida (0 a ${FieldValidators.MAX_PET_AGE_YEARS} años)") }
            return
        }
        val peso = FieldValidators.parsePositiveDouble(pesoRaw, allowZero = false)
        if (peso == null) {
            _uiState.update { it.copy(errorMessage = "Ingresa un peso válido mayor a 0") }
            return
        }
        if (idCliente <= 0) {
            _uiState.update { it.copy(errorMessage = "Selecciona un dueño válido") }
            return
        }

        val fecha = fechaOriginal.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.actualizar(id, nom, raz, edad, peso, idCliente, fecha)) {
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
                        it.copy(isLoading = false, successMessage = "Paciente eliminado con éxito")
                    }
                    cargarPacientes()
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
