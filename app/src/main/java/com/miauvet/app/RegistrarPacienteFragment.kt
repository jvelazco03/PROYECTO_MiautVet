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
import com.miauvet.app.databinding.FragmentRegistrarPacienteBinding
import com.miauvet.app.ui.viewmodel.PacientesViewModel
import kotlinx.coroutines.launch

class RegistrarPacienteFragment : Fragment() {

    private var _binding: FragmentRegistrarPacienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PacientesViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private var opcionesClientes: List<Pair<Int, String>> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrarPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnGuardar.setOnClickListener { ejecutarRegistro() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
        viewModel.cargarOpcionesClientes()
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnGuardar.isEnabled = !state.isLoading
                    if (state.opcionesClientes != opcionesClientes) {
                        opcionesClientes = state.opcionesClientes
                        actualizarSpinnerDuenios(opcionesClientes)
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

    private fun actualizarSpinnerDuenios(opciones: List<Pair<Int, String>>) {
        val etiquetas = if (opciones.isEmpty()) listOf("Sin dueños registrados") else opciones.map { it.second }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, etiquetas)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spDuenio.adapter = adapter
    }

    private fun ejecutarRegistro() {
        val pos = binding.spDuenio.selectedItemPosition
        val idCliente = if (pos in opcionesClientes.indices) opcionesClientes[pos].first else -1
        viewModel.registrar(
            nombre = binding.etNombre.text?.toString().orEmpty(),
            raza = binding.etRaza.text?.toString().orEmpty(),
            edadRaw = binding.etEdad.text?.toString().orEmpty(),
            pesoRaw = binding.etPeso.text?.toString().orEmpty(),
            idCliente = idCliente
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
