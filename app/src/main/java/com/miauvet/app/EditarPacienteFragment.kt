package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.miauvet.app.databinding.FragmentEditarPacienteBinding
import com.miauvet.app.domain.validation.FieldValidators
import com.miauvet.app.ui.viewmodel.PacientesViewModel
import kotlinx.coroutines.launch

class EditarPacienteFragment : Fragment() {

    private var _binding: FragmentEditarPacienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PacientesViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private var idPacienteParaEditar = -1
    private var fechaOriginal = ""
    private var opcionesClientes: List<Pair<Int, String>> = emptyList()
    private var formularioInicializado = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        idPacienteParaEditar = arguments?.getInt("id_paciente") ?: -1
        if (idPacienteParaEditar == -1) {
            Toast.makeText(requireContext(), "Error al cargar paciente", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        binding.btnGuardar.setOnClickListener { actualizarInformacion() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
        viewModel.cargarPacienteParaEdicion(idPacienteParaEditar)
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnGuardar.isEnabled = !state.isLoading
                    if (state.opcionesClientes != opcionesClientes) {
                        opcionesClientes = state.opcionesClientes
                        val etiquetas = opcionesClientes.map { it.second }
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            etiquetas
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spDuenio.adapter = adapter
                    }
                    val paciente = state.selectedPaciente
                    if (paciente != null && !formularioInicializado) {
                        binding.etNombre.setText(paciente.nombre)
                        binding.etRaza.setText(paciente.raza)
                        binding.etEdad.setText(paciente.edad.toString())
                        binding.etPeso.setText(FieldValidators.formatDecimal(paciente.peso))
                        fechaOriginal = paciente.fechaRegistro
                        val idx = opcionesClientes.indexOfFirst { it.first == paciente.idCliente }
                        if (idx >= 0) binding.spDuenio.setSelection(idx)
                        formularioInicializado = true
                    }
                    state.errorMessage?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        viewModel.consumirEventos()
                    }
                    if (state.savedSuccessfully) {
                        state.successMessage?.let {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        }
                        viewModel.consumirEventos()
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }

    private fun actualizarInformacion() {
        val pos = binding.spDuenio.selectedItemPosition
        val idCliente = if (pos in opcionesClientes.indices) opcionesClientes[pos].first else -1
        viewModel.actualizar(
            id = idPacienteParaEditar,
            nombre = binding.etNombre.text?.toString().orEmpty(),
            raza = binding.etRaza.text?.toString().orEmpty(),
            edadRaw = binding.etEdad.text?.toString().orEmpty(),
            pesoRaw = binding.etPeso.text?.toString().orEmpty(),
            idCliente = idCliente,
            fechaOriginal = fechaOriginal
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
