package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.miauvet.app.adapters.PacienteAdapter
import com.miauvet.app.databinding.FragmentPacientesBinding
import com.miauvet.app.domain.model.Paciente
import com.miauvet.app.ui.viewmodel.PacientesViewModel
import kotlinx.coroutines.launch

class PacientesFragment : Fragment() {

    private var _binding: FragmentPacientesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: PacientesViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private lateinit var adapter: PacienteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prepararLista()
        configurarEventos()
        observarEstado()
    }

    private fun prepararLista() {
        adapter = PacienteAdapter(emptyList()) { paciente ->
            mostrarDialogoDeOpciones(paciente)
        }
        binding.rvPacientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPacientes.adapter = adapter
    }

    private fun configurarEventos() {
        binding.btnNuevoPaciente.setOnClickListener {
            findNavController().navigate(R.id.action_pacientesFragment_to_registrarPacienteFragment)
        }
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.updateData(state.items)
                    state.errorMessage?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        viewModel.consumirEventos()
                    }
                    state.successMessage?.let {
                        Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                        viewModel.consumirEventos()
                    }
                }
            }
        }
    }

    private fun mostrarDialogoDeOpciones(paciente: Paciente) {
        val opciones = arrayOf("Editar", "Eliminar")
        AlertDialog.Builder(requireContext())
            .setTitle("Opciones para ${paciente.nombre}")
            .setItems(opciones) { _, position ->
                when (position) {
                    0 -> irAEditar(paciente)
                    1 -> preguntarSiElimina(paciente)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun irAEditar(paciente: Paciente) {
        val bundle = Bundle().apply { putInt("id_paciente", paciente.id) }
        findNavController().navigate(R.id.action_pacientesFragment_to_editarPacienteFragment, bundle)
    }

    private fun preguntarSiElimina(paciente: Paciente) {
        AlertDialog.Builder(requireContext())
            .setTitle("Eliminar Mascota")
            .setMessage("¿Estás seguro de que deseas eliminar a ${paciente.nombre}?")
            .setPositiveButton("Sí") { _, _ -> viewModel.eliminar(paciente.id) }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarPacientes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
