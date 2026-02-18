package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.miauvet.app.adapters.Paciente
import com.miauvet.app.adapters.PacienteAdapter
import com.miauvet.app.database.PacienteDao
import com.miauvet.app.databinding.FragmentPacientesBinding

class PacientesFragment : Fragment() {

    private var _binding: FragmentPacientesBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: PacienteDao
    private lateinit var adapter: PacienteAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPacientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dao = PacienteDao(requireContext())
        prepararLista()
        configurarEventos()
        actualizarDatosPantalla()
    }

    private fun prepararLista() {
        adapter = PacienteAdapter(ArrayList<Paciente>()) { paciente ->
            mostrarDialogoDeOpciones(paciente)
        }
        binding.rvPacientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPacientes.adapter = adapter
    }

    private fun configurarEventos() {
        // Navegar a Registro
        binding.btnNuevoPaciente.setOnClickListener {
            findNavController().navigate(R.id.action_pacientesFragment_to_registrarPacienteFragment)
        }

        // Volver al Menú
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun actualizarDatosPantalla() {
        // ORDEN CLAVE: Primero traemos los datos de apoyo (el mapa)
        // y luego abrimos el cursor principal para evitar conflictos de conexión.
        val mapaDuenios = dao.listarNombresClientes()
        val cursor = dao.listarPacientes()
        val listaPacientes = ArrayList<Paciente>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_paciente"))
                val nombre = cursor.getString(cursor.getColumnIndexOrThrow("nombre"))
                val raza = cursor.getString(cursor.getColumnIndexOrThrow("raza"))
                val edad = cursor.getString(cursor.getColumnIndexOrThrow("edad"))
                val peso = cursor.getString(cursor.getColumnIndexOrThrow("peso"))
                val idCliente = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente"))

                var nombreDuenio = mapaDuenios[idCliente] ?: "Desconocido"

                val p = Paciente(id, nombre, raza, edad, peso, nombreDuenio)
                listaPacientes.add(p)
            } while (cursor.moveToNext())
        }
        cursor.close() // Cerramos cursor siempre para liberar memoria

        adapter.updateData(listaPacientes)
    }

    private fun mostrarDialogoDeOpciones(paciente: Paciente) {
        val opciones = arrayOf("Editar", "Eliminar")
        val constructor = AlertDialog.Builder(requireContext())
        constructor.setTitle("Opciones para " + paciente.nombre)
        constructor.setItems(opciones) { _, position ->
            if (position == 0) {
                irAEditar(paciente)
            } else if (position == 1) {
                preguntarSiElimina(paciente)
            }
        }
        constructor.setNegativeButton("Cancelar", null)
        constructor.show()
    }

    private fun irAEditar(paciente: Paciente) {
        // Enviamos el ID mediante el Bundle hacia el Fragment de edición
        val bundle = Bundle()
        bundle.putInt("id_paciente", paciente.id)

        // ¡Ya podemos activar esta línea!
        findNavController().navigate(R.id.action_pacientesFragment_to_editarPacienteFragment, bundle)
    }

    private fun preguntarSiElimina(paciente: Paciente) {
        val confirmacion = AlertDialog.Builder(requireContext())
        confirmacion.setTitle("Eliminar Mascota")
        confirmacion.setMessage("¿Estás seguro de que deseas eliminar a ${paciente.nombre}?")
        confirmacion.setPositiveButton("Sí") { _, _ ->
            if (dao.eliminarPaciente(paciente.id)) {
                Toast.makeText(requireContext(), "Paciente eliminado con éxito", Toast.LENGTH_SHORT).show()
                actualizarDatosPantalla()
            }
        }
        confirmacion.setNegativeButton("No", null)
        confirmacion.show()
    }

    override fun onResume() {
        super.onResume()
        actualizarDatosPantalla()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}