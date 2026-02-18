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
import com.miauvet.app.adapters.Veterinario
import com.miauvet.app.adapters.VeterinarioAdapter
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.databinding.FragmentVeterinariosBinding // Asegúrate que el XML se llame fragment_veterinarios.xml

class VeterinariosFragment : Fragment() {

    private var _binding: FragmentVeterinariosBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: VeterinarioDao
    private lateinit var gestorLista: VeterinarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVeterinariosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = VeterinarioDao(requireContext())

        configurarRecyclerView()
        configurarClicks()
        rellenarLista()
    }

    private fun configurarRecyclerView() {
        gestorLista = VeterinarioAdapter(ArrayList<Veterinario>()) { doctor ->
            mostrarOpcionesDoctor(doctor)
        }
        binding.rvVeterinarios.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVeterinarios.adapter = gestorLista
    }

    private fun configurarClicks() {
        // Ir a Registrar
        binding.btnNuevoVeterinario.setOnClickListener {
            findNavController().navigate(R.id.action_veterinariosFragment_to_registrarVeterinarioFragment)
        }

        // Volver al Menú
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun rellenarLista() {
        val datos = dao.listarVeterinarios()
        val listaDeDoctores = ArrayList<Veterinario>()

        if (datos.moveToFirst()) {
            do {
                val id = datos.getInt(datos.getColumnIndexOrThrow("id_veterinario"))
                val nom = datos.getString(datos.getColumnIndexOrThrow("nombres"))
                val ape = datos.getString(datos.getColumnIndexOrThrow("apellidos"))
                val esp = datos.getString(datos.getColumnIndexOrThrow("especialidad"))
                val est = datos.getString(datos.getColumnIndexOrThrow("estado"))
                val fec = datos.getString(datos.getColumnIndexOrThrow("fecha_ingreso"))

                val v = Veterinario(id, nom, ape, esp, est, fec)
                listaDeDoctores.add(v)
            } while (datos.moveToNext())
        }
        datos.close()

        gestorLista.actualizarLista(listaDeDoctores)
    }

    private fun mostrarOpcionesDoctor(doctor: Veterinario) {
        val listaOpciones = arrayOf("Editar", "Eliminar")
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Gestionar a " + doctor.nombres)
        builder.setItems(listaOpciones) { _, position ->
            if (position == 0) {
                irAEditarDoctor(doctor)
            } else if (position == 1) {
                confirmarBorrado(doctor)
            }
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    private fun irAEditarDoctor(doctor: Veterinario) {
        // Pasamos el ID con un Bundle
        val bundle = Bundle()
        bundle.putInt("id_veterinario", doctor.id)

        // Navegamos al fragment de edición (pasando el argumento)
        findNavController().navigate(R.id.action_veterinariosFragment_to_editarVeterinarioFragment, bundle)
    }

    private fun confirmarBorrado(doctor: Veterinario) {
        val alerta = AlertDialog.Builder(requireContext())
        alerta.setTitle("Advertencia")
        alerta.setMessage("¿De verdad quieres quitar de la lista a " + doctor.nombres + "?")
        alerta.setPositiveButton("Sí, borrar") { _, _ ->
            val exito = dao.eliminarVeterinario(doctor.id)
            if (exito) {
                Toast.makeText(requireContext(), "Veterinario eliminado", Toast.LENGTH_SHORT).show()
                rellenarLista()
            }
        }
        alerta.setNegativeButton("No", null)
        alerta.show()
    }

    override fun onResume() {
        super.onResume()
        rellenarLista()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}