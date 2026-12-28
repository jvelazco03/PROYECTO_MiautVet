package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.miauvet.app.databinding.FragmentEditarClienteBinding
import com.miauvet.app.ui.viewmodel.ClientesViewModel
import kotlinx.coroutines.launch

class EditarClienteFragment : Fragment() {

    private var _binding: FragmentEditarClienteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClientesViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private var idCliente = -1
    private var fechaOriginal = ""
    private var formularioInicializado = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarClienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        idCliente = arguments?.getInt("id_cliente") ?: -1
        if (idCliente == -1) {
            findNavController().popBackStack()
            return
        }

        binding.btnGuardar.setOnClickListener { aplicarCambios() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
        viewModel.cargarCliente(idCliente)
    }

    private fun aplicarCambios() {
        viewModel.actualizar(
            id = idCliente,
            nombres = binding.etNombres.text?.toString().orEmpty(),
            apellidos = binding.etApellidos.text?.toString().orEmpty(),
            dni = binding.etDni.text?.toString().orEmpty(),
            telefono = binding.etTelefono.text?.toString().orEmpty(),
            direccion = binding.etDireccion.text?.toString().orEmpty(),
            fechaOriginal = fechaOriginal
        )
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnGuardar.isEnabled = !state.isLoading
                    val cliente = state.selectedCliente
                    if (cliente != null && !formularioInicializado) {
                        binding.etNombres.setText(cliente.nombres)
                        binding.etApellidos.setText(cliente.apellidos)
                        binding.etDni.setText(cliente.dni)
                        binding.etTelefono.setText(cliente.telefono)
                        binding.etDireccion.setText(cliente.direccion)
                        fechaOriginal = cliente.fechaRegistro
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
