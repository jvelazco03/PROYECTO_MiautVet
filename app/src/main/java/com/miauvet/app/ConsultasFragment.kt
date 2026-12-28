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
import com.miauvet.app.adapters.ConsultaAdapter
import com.miauvet.app.databinding.FragmentConsultasBinding
import com.miauvet.app.domain.model.ConsultaMedica
import com.miauvet.app.ui.viewmodel.ConsultasViewModel
import kotlinx.coroutines.launch

class ConsultasFragment : Fragment() {

    private var _binding: FragmentConsultasBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConsultasViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private lateinit var puenteLista: ConsultaAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConsultasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        iniciarLista()
        ponerAlEscucha()
        observarEstado()
    }

    private fun iniciarLista() {
        puenteLista = ConsultaAdapter(emptyList()) { consulta ->
            mostrarMenuOpciones(consulta)
        }
        binding.rvConsultas.layoutManager = LinearLayoutManager(requireContext())
        binding.rvConsultas.adapter = puenteLista
    }

    private fun ponerAlEscucha() {
        binding.btnNuevaConsulta.setOnClickListener {
            findNavController().navigate(R.id.action_consultasFragment_to_registrarConsultaFragment)
        }
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    puenteLista.actualizarConsultas(state.items)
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

    private fun mostrarMenuOpciones(consulta: ConsultaMedica) {
        val opciones = arrayOf("Ver/Editar Detalles", "Borrar Consulta")
        AlertDialog.Builder(requireContext())
            .setTitle("Consulta de ${consulta.nombrePaciente}")
            .setItems(opciones) { _, position ->
                when (position) {
                    0 -> irAEditar(consulta)
                    1 -> confirmarBorrado(consulta)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun irAEditar(consulta: ConsultaMedica) {
        val bundle = Bundle().apply { putInt("id_consulta", consulta.id) }
        findNavController().navigate(R.id.action_consultasFragment_to_editarConsultaFragment, bundle)
    }

    private fun confirmarBorrado(consulta: ConsultaMedica) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmación")
            .setMessage("¿Estás seguro de que deseas eliminar esta consulta?")
            .setPositiveButton("Sí, eliminar") { _, _ -> viewModel.eliminar(consulta.id) }
            .setNegativeButton("No", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.cargarConsultas()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
