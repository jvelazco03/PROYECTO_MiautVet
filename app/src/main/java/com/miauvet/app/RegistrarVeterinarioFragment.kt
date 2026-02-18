package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.databinding.FragmentRegistrarVeterinarioBinding // Binding generado
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistrarVeterinarioFragment : Fragment() {

    private var _binding: FragmentRegistrarVeterinarioBinding? = null
    private val binding get() = _binding!!

    private lateinit var bd: VeterinarioDao

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrarVeterinarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bd = VeterinarioDao(requireContext())
        prepararInteraccion()
    }

    private fun prepararInteraccion() {
        binding.btnGuardar.setOnClickListener {
            evaluarYRegistrar()
        }

        binding.btnCancelar.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun evaluarYRegistrar() {
        val nombres = binding.etNombres.text.toString().trim()
        val apellidos = binding.etApellidos.text.toString().trim()
        val especialidad = binding.etEspecialidad.text.toString().trim()
        val estadoElegido = binding.spEstado.selectedItem.toString()

        if (nombres.isEmpty() || apellidos.isEmpty() || especialidad.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los datos", Toast.LENGTH_SHORT).show()
            return
        }

        val fechaDeHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val funciono = bd.insertarVeterinario(nombres, apellidos, especialidad, estadoElegido, fechaDeHoy)

        if (funciono) {
            Toast.makeText(requireContext(), "¡Veterinario registrado!", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        } else {
            Toast.makeText(requireContext(), "Error al guardar", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}