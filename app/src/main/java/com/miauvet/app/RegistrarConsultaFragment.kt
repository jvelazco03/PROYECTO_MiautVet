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
import com.miauvet.app.databinding.FragmentRegistrarConsultaBinding
import com.miauvet.app.ui.viewmodel.ConsultasViewModel
import kotlinx.coroutines.launch

class RegistrarConsultaFragment : Fragment() {

    private var _binding: FragmentRegistrarConsultaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConsultasViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private var opcionesPacientes: List<Pair<Int, String>> = emptyList()
    private var opcionesVeterinarios: List<Pair<Int, String>> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrarConsultaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnGuardar.setOnClickListener { guardarNuevaConsulta() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
        viewModel.cargarOpcionesFormulario()
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnGuardar.isEnabled = !state.isLoading
                    if (state.opcionesPacientes != opcionesPacientes) {
                        opcionesPacientes = state.opcionesPacientes
                        val etiquetas = if (opcionesPacientes.isEmpty()) {
                            listOf("Sin pacientes registrados")
                        } else {
                            opcionesPacientes.map { it.second }
                        }
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            etiquetas
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spPaciente.adapter = adapter
                    }
                    if (state.opcionesVeterinarios != opcionesVeterinarios) {
                        opcionesVeterinarios = state.opcionesVeterinarios
                        val etiquetas = if (opcionesVeterinarios.isEmpty()) {
                            listOf("Sin veterinarios registrados")
                        } else {
                            opcionesVeterinarios.map { it.second }
                        }
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            etiquetas
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spVeterinario.adapter = adapter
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

    private fun guardarNuevaConsulta() {
        val posPac = binding.spPaciente.selectedItemPosition
        val posVet = binding.spVeterinario.selectedItemPosition
        val idPaciente = if (posPac in opcionesPacientes.indices) opcionesPacientes[posPac].first else -1
        val idVeterinario = if (posVet in opcionesVeterinarios.indices) opcionesVeterinarios[posVet].first else -1
        viewModel.registrar(
            idPaciente = idPaciente,
            idVeterinario = idVeterinario,
            motivo = binding.etMotivo.text?.toString().orEmpty(),
            diagnostico = binding.etDiagnostico.text?.toString().orEmpty(),
            precioRaw = binding.etPrecio.text?.toString().orEmpty()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
