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
import com.miauvet.app.databinding.FragmentEditarConsultaBinding
import com.miauvet.app.domain.validation.FieldValidators
import com.miauvet.app.ui.viewmodel.ConsultasViewModel
import kotlinx.coroutines.launch

class EditarConsultaFragment : Fragment() {

    private var _binding: FragmentEditarConsultaBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ConsultasViewModel by viewModels {
        AppViewModelFactory((requireActivity().application as MiauVetApplication).container)
    }
    private var idConsulta = -1
    private var opcionesPacientes: List<Pair<Int, String>> = emptyList()
    private var opcionesVeterinarios: List<Pair<Int, String>> = emptyList()
    private var formularioInicializado = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarConsultaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        idConsulta = arguments?.getInt("id_consulta") ?: -1
        if (idConsulta == -1) {
            findNavController().popBackStack()
            return
        }

        binding.btnActualizar.setOnClickListener { guardarActualizacion() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
        observarEstado()
        viewModel.cargarConsultaParaEdicion(idConsulta)
    }

    private fun observarEstado() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.btnActualizar.isEnabled = !state.isLoading
                    if (state.opcionesPacientes != opcionesPacientes) {
                        opcionesPacientes = state.opcionesPacientes
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            opcionesPacientes.map { it.second }
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spPaciente.adapter = adapter
                    }
                    if (state.opcionesVeterinarios != opcionesVeterinarios) {
                        opcionesVeterinarios = state.opcionesVeterinarios
                        val adapter = ArrayAdapter(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            opcionesVeterinarios.map { it.second }
                        )
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        binding.spVeterinario.adapter = adapter
                    }
                    val consulta = state.selectedConsulta
                    if (consulta != null && !formularioInicializado) {
                        binding.etMotivo.setText(consulta.motivo)
                        binding.etDiagnostico.setText(consulta.diagnostico)
                        binding.etPrecio.setText(FieldValidators.formatCurrencyAmount(consulta.precio))
                        binding.etFecha.setText(consulta.fecha)
                        val idxPac = opcionesPacientes.indexOfFirst { it.first == consulta.idPaciente }
                        if (idxPac >= 0) binding.spPaciente.setSelection(idxPac)
                        val idxVet = opcionesVeterinarios.indexOfFirst { it.first == consulta.idVeterinario }
                        if (idxVet >= 0) binding.spVeterinario.setSelection(idxVet)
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

    private fun guardarActualizacion() {
        val posPac = binding.spPaciente.selectedItemPosition
        val posVet = binding.spVeterinario.selectedItemPosition
        val idPac = if (posPac in opcionesPacientes.indices) opcionesPacientes[posPac].first else -1
        val idVet = if (posVet in opcionesVeterinarios.indices) opcionesVeterinarios[posVet].first else -1
        viewModel.actualizar(
            id = idConsulta,
            idPaciente = idPac,
            idVeterinario = idVet,
            motivo = binding.etMotivo.text?.toString().orEmpty(),
            diagnostico = binding.etDiagnostico.text?.toString().orEmpty(),
            precioRaw = binding.etPrecio.text?.toString().orEmpty(),
            fecha = binding.etFecha.text?.toString().orEmpty()
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
