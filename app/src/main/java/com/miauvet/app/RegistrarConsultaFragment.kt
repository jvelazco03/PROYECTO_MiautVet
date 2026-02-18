package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.miauvet.app.database.ConsultaDao
import com.miauvet.app.database.PacienteDao
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.databinding.FragmentRegistrarConsultaBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegistrarConsultaFragment : Fragment() {

    private var _binding: FragmentRegistrarConsultaBinding? = null
    private val binding get() = _binding!!
    private lateinit var dao: ConsultaDao

    private var mapaPacientes = HashMap<Int, String>()
    private var mapaVeterinarios = HashMap<Int, String>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegistrarConsultaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dao = ConsultaDao(requireContext())

        cargarSpacientes()
        cargarSveterinarios()
        prepararBotones()
    }

    private fun cargarSpacientes() {
        val pDao = PacienteDao(requireContext())
        val cursor = pDao.listarPacientes()
        val nombres = ArrayList<String>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente"))
                val nom = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                nombres.add(nom)
                mapaPacientes[id] = nom
            } while (cursor.moveToNext())
        }
        cursor.close()

        val adapt = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombres)
        adapt.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spPaciente.adapter = adapt
    }

    private fun cargarSveterinarios() {
        val vDao = VeterinarioDao(requireContext())
        val datos = vDao.listarVeterinarios()
        val nombres = ArrayList<String>()

        if (datos.moveToFirst()) {
            do {
                val id = datos.getInt(datos.getColumnIndexOrThrow("id_veterinario"))
                val nom = datos.getString(datos.getColumnIndexOrThrow("nombres"))
                nombres.add(nom)
                mapaVeterinarios[id] = nom
            } while (datos.moveToNext())
        }
        datos.close()

        val adapt = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombres)
        adapt.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spVeterinario.adapter = adapt
    }

    private fun prepararBotones() {
        binding.btnGuardar.setOnClickListener { guardarNuevaConsulta() }
        binding.btnCancelar.setOnClickListener { findNavController().popBackStack() }
    }

    private fun guardarNuevaConsulta() {
        val motivo = binding.etMotivo.text.toString().trim()
        val diagnostico = binding.etDiagnostico.text.toString().trim()
        val precio = binding.etPrecio.text.toString().trim()

        if (motivo.isEmpty() || diagnostico.isEmpty() || precio.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        var idPaciente = -1
        val nomPacienteElegido = binding.spPaciente.selectedItem?.toString() ?: ""
        for (item in mapaPacientes) { if (item.value == nomPacienteElegido) idPaciente = item.key }

        var idVeterinario = -1
        val nomVetElegido = binding.spVeterinario.selectedItem?.toString() ?: ""
        for (item in mapaVeterinarios) { if (item.value == nomVetElegido) idVeterinario = item.key }

        if (idPaciente == -1 || idVeterinario == -1) {
            Toast.makeText(requireContext(), "Selecciona paciente y veterinario", Toast.LENGTH_SHORT).show()
            return
        }

        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        if (dao.insertarConsulta(idPaciente, idVeterinario, motivo, diagnostico, precio, fechaHoy)) {
            Toast.makeText(requireContext(), "¡Consulta registrada!", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}