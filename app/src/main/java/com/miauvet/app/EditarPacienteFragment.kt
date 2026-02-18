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
import com.miauvet.app.databinding.FragmentEditarPacienteBinding // <--- AHORA USA EL XML DE EDITAR
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditarPacienteFragment : Fragment() {

    // Usamos el binding específico de Editar
    private var _binding: FragmentEditarPacienteBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: PacienteDao
    private var idPacienteParaEditar = -1
    private var fechaOriginal = ""
    private var mapaDuenios = HashMap<Int, String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflamos fragment_editar_paciente.xml
        _binding = FragmentEditarPacienteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = PacienteDao(requireContext())

        // Obtenemos el ID que nos pasó la lista (navArgs)
        idPacienteParaEditar = arguments?.getInt("id_paciente") ?: -1

        if (idPacienteParaEditar == -1) {
            Toast.makeText(requireContext(), "Error al cargar paciente", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        rellenarDuenios()
        cargarInformacionActual()

        binding.btnGuardar.setOnClickListener {
            actualizarInformacion()
        }
        binding.btnCancelar.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    // ... (El resto de métodos: rellenarDuenios, cargarInformacionActual, actualizarInformacion SON IGUALES) ...
    // Solo cópialos del código anterior, ya que la lógica no cambia, solo el XML.

    private fun rellenarDuenios() {
        val datosDuenios = dao.listarNombresClientes()
        val nombresParaLista = ArrayList<String>()
        for (item in datosDuenios) {
            nombresParaLista.add(item.value)
            mapaDuenios[item.key] = item.value
        }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nombresParaLista)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spDuenio.adapter = adapter
    }

    private fun cargarInformacionActual() {
        val cursor = dao.listarPacientes()
        if (cursor.moveToFirst()) {
            var encontrado = false
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente"))
                if (id == idPacienteParaEditar) {
                    binding.etNombre.setText(cursor.getString(cursor.getColumnIndexOrThrow("nombre")))
                    binding.etRaza.setText(cursor.getString(cursor.getColumnIndexOrThrow("raza")))
                    binding.etEdad.setText(cursor.getString(cursor.getColumnIndexOrThrow("edad")))
                    binding.etPeso.setText(cursor.getString(cursor.getColumnIndexOrThrow("peso")))
                    fechaOriginal = cursor.getString(cursor.getColumnIndexOrThrow("fecha_registro"))

                    val idDuenioActual = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente"))
                    val nombreDuenio = mapaDuenios[idDuenioActual] ?: ""

                    for (i in 0 until binding.spDuenio.count) {
                        if (binding.spDuenio.getItemAtPosition(i).toString() == nombreDuenio) {
                            binding.spDuenio.setSelection(i)
                            break
                        }
                    }
                    encontrado = true
                }
            } while (cursor.moveToNext() && !encontrado)
        }
        cursor.close()
    }

    private fun actualizarInformacion() {
        val nom = binding.etNombre.text.toString().trim()
        val raz = binding.etRaza.text.toString().trim()
        val eda = binding.etEdad.text.toString().trim()
        val pes = binding.etPeso.text.toString().trim()

        if (nom.isEmpty() || raz.isEmpty() || eda.isEmpty() || pes.isEmpty()) {
            Toast.makeText(requireContext(), "No dejes campos vacíos", Toast.LENGTH_SHORT).show()
            return
        }

        var idDuenio = -1
        val nomDuenioElegido = binding.spDuenio.selectedItem.toString()
        for (entrada in mapaDuenios) {
            if (entrada.value == nomDuenioElegido) { idDuenio = entrada.key; break }
        }

        if (fechaOriginal.isEmpty()) {
            fechaOriginal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }

        val exito = dao.actualizarPaciente(idPacienteParaEditar, nom, raz, eda, pes, idDuenio, fechaOriginal)

        if (exito) {
            Toast.makeText(requireContext(), "Datos actualizados", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        } else {
            Toast.makeText(requireContext(), "Error al actualizar", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}