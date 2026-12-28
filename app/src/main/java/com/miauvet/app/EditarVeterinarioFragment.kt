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
import com.miauvet.app.databinding.FragmentEditarVeterinarioBinding
import com.miauvet.app.ui.viewmodel.VeterinariosViewModel
import kotlinx.coroutines.launch

class EditarVeterinarioFragment : Fragment() {

    private var _binding: FragmentEditarVeterinarioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VeterinariosViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private var idVetAEditar = -1
    private var fechaOriginal = ""
    private var formularioInicializado = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarVeterinarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        idVetAEditar = arguments?.getInt("id_veterinario") ?: -1
        if (idVetAEditar == -1) {
            Toast.makeText(requireContext(), "Error al cargar veterinario", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        binding.btnGuardar.setOnClickListener { guardarCambios() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
        viewModel.cargarVeterinario(idVetAEditar)
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnGuardar.isEnabled = !state.isLoading
                    val vet = state.selectedVeterinario
                    if (vet != null && !formularioInicializado) {
                        binding.etNombres.setText(vet.nombres)
                        binding.etApellidos.setText(vet.apellidos)
                        binding.etEspecialidad.setText(vet.especialidad)
                        fechaOriginal = vet.fechaIngreso
                        for (i in 0 until binding.spEstado.count) {
                            if (binding.spEstado.getItemAtPosition(i).toString() == vet.estado) {
                                binding.spEstado.setSelection(i)
                                break
                            }
                        }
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

    private fun guardarCambios() {
        viewModel.actualizar(
            id = idVetAEditar,
            nombres = binding.etNombres.text?.toString().orEmpty(),
            apellidos = binding.etApellidos.text?.toString().orEmpty(),
            especialidad = binding.etEspecialidad.text?.toString().orEmpty(),
            estado = binding.spEstado.selectedItem?.toString().orEmpty(),
            fechaOriginal = fechaOriginal
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
