package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.miauvet.app.database.PacienteDao
import com.miauvet.app.databinding.FragmentRegistrarPacienteBinding // Asegúrate de que el XML se llame así
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistrarPacienteFragment : Fragment() {

    private var _binding: FragmentRegistrarPacienteBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: PacienteDao
    private var mapaDuenios = HashMap<Int, String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrarPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = PacienteDao(requireContext())
        rellenarSelectorDeDuenios()
        configurarBotones()
    }

    private fun rellenarSelectorDeDuenios() {
        val datosDuenios = dao.listarNombresClientes()
        val nombresParaLista = ArrayList<String>()

        for (item in datosDuenios) {
            nombresParaLista.add(item.value)
            mapaDuenios[item.key] = item.value
        }

        if (nombresParaLista.isEmpty()) {
            nombresParaLista.add("Sin dueños registrados")
        }

        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombresParaLista)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spDuenio.adapter = adapter
    }

    private fun configurarBotones() {
        binding.btnGuardar.setOnClickListener {
            ejecutarRegistro()
        }

        binding.btnCancelar.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun ejecutarRegistro() {
        val nombre = binding.etNombre.text.toString().trim()
        val raza = binding.etRaza.text.toString().trim()
        val edad = binding.etEdad.text.toString().trim()
        val peso = binding.etPeso.text.toString().trim()

        if (nombre.isEmpty() || raza.isEmpty() || edad.isEmpty() || peso.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (mapaDuenios.isEmpty()) {
            Toast.makeText(requireContext(), "No hay dueños disponibles", Toast.LENGTH_SHORT).show()
            return
        }

        val nombreSeleccionado = binding.spDuenio.selectedItem.toString()
        var idDuenioElegido = -1

        for (entry in mapaDuenios) {
            if (entry.value == nombreSeleccionado) {
                idDuenioElegido = entry.key
                break
            }
        }

        if (idDuenioElegido == -1) {
            Toast.makeText(requireContext(), "Selecciona un dueño válido", Toast.LENGTH_SHORT).show()
            return
        }

        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val exito = dao.insertarPaciente(nombre, raza, edad, peso, idDuenioElegido, fechaHoy)

        if (exito) {
            Toast.makeText(requireContext(), "¡Gatito registrado!", Toast.LENGTH_SHORT).show()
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