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
import com.miauvet.app.adapters.ClienteAdapter
import com.miauvet.app.databinding.FragmentClientesBinding
import com.miauvet.app.domain.model.Cliente
import com.miauvet.app.ui.viewmodel.ClientesViewModel
import kotlinx.coroutines.launch

class ClientesFragment : Fragment() {

    private var _binding: FragmentClientesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ClientesViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private lateinit var manejadorLista: ClienteAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prepararRecycler()
        configurarAcciones()
        observarEstado()
    }

    private fun prepararRecycler() {
        manejadorLista = ClienteAdapter(emptyList()) { persona ->
            abrirMenuDeAcciones(persona)
        }
        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvClientes.adapter = manejadorLista
    }

    private fun configurarAcciones() {
        binding.btnNuevoCliente.setOnClickListener {
            findNavController().navigate(R.id.action_clientesFragment_to_registrarClienteFragment)
        }
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    manejadorLista.refrescarLista(state.items)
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

    private fun abrirMenuDeAcciones(persona: Cliente) {
        val opcionesDisponibles = arrayOf("Editar Datos", "Borrar del Sistema")
        AlertDialog.Builder(requireContext())
            .setTitle("Acciones para ${persona.nombres}")
            .setItems(opcionesDisponibles) { _, posicion ->
                when (posicion) {
                    0 -> irAEditar(persona)
                    1 -> confirmarBorrado(persona)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun irAEditar(persona: Cliente) {
        val bundle = Bundle().apply { putInt("id_cliente", persona.id) }
        findNavController().navigate(R.id.action_clientesFragment_to_editarClienteFragment, bundle)
    }

    private fun confirmarBorrado(persona: Cliente) {
        AlertDialog.Builder(requireContext())
            .setTitle("¡Atención!")
            .setMessage("¿Estás seguro de quitar a ${persona.nombres} de la base de datos?")
            .setPositiveButton("Sí, quitar") { _, _ -> viewModel.eliminar(persona.id) }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarClientes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
