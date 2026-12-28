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
import com.miauvet.app.adapters.VeterinarioAdapter
import com.miauvet.app.databinding.FragmentVeterinariosBinding
import com.miauvet.app.domain.model.Veterinario
import com.miauvet.app.ui.viewmodel.VeterinariosViewModel
import kotlinx.coroutines.launch

class VeterinariosFragment : Fragment() {

    private var _binding: FragmentVeterinariosBinding? = null
    private val binding get() = _binding!!

    private val viewModel: VeterinariosViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private lateinit var gestorLista: VeterinarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVeterinariosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarRecyclerView()
        configurarClicks()
        observarEstado()
    }

    private fun configurarRecyclerView() {
        gestorLista = VeterinarioAdapter(emptyList()) { doctor ->
            mostrarOpcionesDoctor(doctor)
        }
        binding.rvVeterinarios.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVeterinarios.adapter = gestorLista
    }

    private fun configurarClicks() {
        binding.btnNuevoVeterinario.setOnClickListener {
            findNavController().navigate(R.id.action_veterinariosFragment_to_registrarVeterinarioFragment)
        }
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    gestorLista.actualizarLista(state.items)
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

    private fun mostrarOpcionesDoctor(doctor: Veterinario) {
        val listaOpciones = arrayOf("Editar", "Eliminar")
        AlertDialog.Builder(requireContext())
            .setTitle("Gestionar a ${doctor.nombres}")
            .setItems(listaOpciones) { _, position ->
                when (position) {
                    0 -> irAEditarDoctor(doctor)
                    1 -> confirmarBorrado(doctor)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun irAEditarDoctor(doctor: Veterinario) {
        val bundle = Bundle().apply { putInt("id_veterinario", doctor.id) }
        findNavController().navigate(R.id.action_veterinariosFragment_to_editarVeterinarioFragment, bundle)
    }

    private fun confirmarBorrado(doctor: Veterinario) {
        AlertDialog.Builder(requireContext())
            .setTitle("Advertencia")
            .setMessage("¿De verdad quieres quitar de la lista a ${doctor.nombres}?")
            .setPositiveButton("Sí, borrar") { _, _ -> viewModel.eliminar(doctor.id) }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarVeterinarios()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
