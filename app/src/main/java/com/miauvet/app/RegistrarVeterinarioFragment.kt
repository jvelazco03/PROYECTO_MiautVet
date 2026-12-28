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
import com.miauvet.app.databinding.FragmentRegistrarVeterinarioBinding
import com.miauvet.app.ui.viewmodel.VeterinariosViewModel
import kotlinx.coroutines.launch

class RegistrarVeterinarioFragment : Fragment() {

    private var _binding: FragmentRegistrarVeterinarioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VeterinariosViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrarVeterinarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnGuardar.setOnClickListener { evaluarYRegistrar() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
    }

    private fun evaluarYRegistrar() {
        viewModel.registrar(
            nombres = binding.etNombres.text?.toString().orEmpty(),
            apellidos = binding.etApellidos.text?.toString().orEmpty(),
            especialidad = binding.etEspecialidad.text?.toString().orEmpty(),
            estado = binding.spEstado.selectedItem?.toString().orEmpty()
        )
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnGuardar.isEnabled = !state.isLoading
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
