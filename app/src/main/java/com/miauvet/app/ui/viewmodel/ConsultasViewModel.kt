package com.miauvet.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.miauvet.app.data.repository.ConsultaRepository
import com.miauvet.app.domain.model.AppResult
import com.miauvet.app.domain.model.ConsultaMedica
import com.miauvet.app.domain.validation.FieldValidators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConsultasUiState(
    val items: List<ConsultaMedica> = emptyList(),
    val opcionesPacientes: List<Pair<Int, String>> = emptyList(),
    val opcionesVeterinarios: List<Pair<Int, String>> = emptyList(),
    val selectedConsulta: ConsultaMedica? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val savedSuccessfully: Boolean = false
)

class ConsultasViewModel(private val repository: ConsultaRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsultasUiState())
    val uiState: StateFlow<ConsultasUiState> = _uiState.asStateFlow()

    fun cargarConsultas() {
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

    fun cargarOpcionesFormulario() {
        viewModelScope.launch {
            val pacientes = when (val res = repository.listarOpcionesPacientes()) {
                is AppResult.Success -> res.data
                is AppResult.Error -> {
                    _uiState.update { it.copy(errorMessage = res.message) }
                    return@launch
                }
            }
            val veterinarios = when (val res = repository.listarOpcionesVeterinarios()) {
                is AppResult.Success -> res.data
                is AppResult.Error -> {
                    _uiState.update { it.copy(errorMessage = res.message) }
                    return@launch
                }
            }
            _uiState.update {
                it.copy(opcionesPacientes = pacientes, opcionesVeterinarios = veterinarios)
            }
        }
    }

    fun cargarConsultaParaEdicion(id: Int) {
        _uiState.update { it.copy(isLoading = true, selectedConsulta = null) }
        viewModelScope.launch {
            val pacientes = when (val res = repository.listarOpcionesPacientes()) {
                is AppResult.Success -> res.data
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                    return@launch
                }
            }
            val veterinarios = when (val res = repository.listarOpcionesVeterinarios()) {
                is AppResult.Success -> res.data
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                    return@launch
                }
            }
            when (val consultaRes = repository.obtenerPorId(id)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        opcionesPacientes = pacientes,
                        opcionesVeterinarios = veterinarios,
                        selectedConsulta = consultaRes.data,
                        isLoading = false
                    )
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(
                        opcionesPacientes = pacientes,
                        opcionesVeterinarios = veterinarios,
                        isLoading = false,
                        errorMessage = consultaRes.message
                    )
                }
            }
        }
    }

    fun registrar(
        idPaciente: Int,
        idVeterinario: Int,
        motivo: String,
        diagnostico: String,
        precioRaw: String
    ) {
        val mot = motivo.trim()
        val dia = diagnostico.trim()

        if (mot.isEmpty() || dia.isEmpty() || precioRaw.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Completa todos los campos") }
            return
        }
        val precio = FieldValidators.parsePositiveDouble(precioRaw, allowZero = true)
        if (precio == null) {
            _uiState.update { it.copy(errorMessage = "Ingresa un precio válido") }
            return
        }
        if (idPaciente <= 0 || idVeterinario <= 0) {
            _uiState.update { it.copy(errorMessage = "Selecciona paciente y veterinario") }
            return
        }

        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.registrar(idPaciente, idVeterinario, mot, dia, precio, fechaHoy)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "¡Consulta registrada!"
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
        idPaciente: Int,
        idVeterinario: Int,
        motivo: String,
        diagnostico: String,
        precioRaw: String,
        fecha: String
    ) {
        val mot = motivo.trim()
        val dia = diagnostico.trim()
        val fec = fecha.trim()

        if (mot.isEmpty() || dia.isEmpty() || precioRaw.trim().isEmpty() || fec.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Llena todos los campos") }
            return
        }
        val precio = FieldValidators.parsePositiveDouble(precioRaw, allowZero = true)
        if (precio == null) {
            _uiState.update { it.copy(errorMessage = "Ingresa un precio válido") }
            return
        }
        if (!FieldValidators.isValidIsoDate(fec)) {
            _uiState.update { it.copy(errorMessage = "La fecha debe tener formato YYYY-MM-DD") }
            return
        }
        if (idPaciente <= 0 || idVeterinario <= 0) {
            _uiState.update { it.copy(errorMessage = "Selecciona paciente y veterinario") }
            return
        }

        _uiState.update { it.copy(isLoading = true, savedSuccessfully = false) }
        viewModelScope.launch {
            when (val result = repository.actualizar(id, idPaciente, idVeterinario, mot, dia, precio, fec)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        savedSuccessfully = true,
                        successMessage = "Actualizado con éxito"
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
                        it.copy(isLoading = false, successMessage = "Consulta eliminada")
                    }
                    cargarConsultas()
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
