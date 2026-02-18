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
import com.miauvet.app.adapters.ClienteAdapter
import com.miauvet.app.adapters.DueñoMascota
import com.miauvet.app.database.ClienteDao
import com.miauvet.app.databinding.FragmentClientesBinding // Asegúrate que el XML se llame fragment_clientes.xml

class ClientesFragment : Fragment() {

    private var _binding: FragmentClientesBinding? = null
    private val binding get() = _binding!!

    private lateinit var bd: ClienteDao
    private lateinit var manejadorLista: ClienteAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentClientesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bd = ClienteDao(requireContext())

        prepararRecycler()
        configurarAcciones()
        cargarDatosDeClientes()
    }

    private fun prepararRecycler() {
        manejadorLista = ClienteAdapter(ArrayList<DueñoMascota>()) { persona ->
            abrirMenuDeAcciones(persona)
        }
        binding.rvClientes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvClientes.adapter = manejadorLista
    }

    private fun configurarAcciones() {
        // Ir a Registrar
        binding.btnNuevoCliente.setOnClickListener {
            findNavController().navigate(R.id.action_clientesFragment_to_registrarClienteFragment)
        }

        // Volver al Menú
        binding.btnVolverMenu.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun cargarDatosDeClientes() {
        val cursor = bd.listarClientes()
        val listaTemporal = ArrayList<DueñoMascota>()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente"))
                val nom = cursor.getString(cursor.getColumnIndexOrThrow("nombres"))
                val ape = cursor.getString(cursor.getColumnIndexOrThrow("apellidos"))
                val dni = cursor.getString(cursor.getColumnIndexOrThrow("dni"))
                val tel = cursor.getString(cursor.getColumnIndexOrThrow("telefono"))
                val dir = cursor.getString(cursor.getColumnIndexOrThrow("direccion"))
                val fec = cursor.getString(cursor.getColumnIndexOrThrow("fecha_registro"))

                val d = DueñoMascota(id, nom, ape, dni, tel, dir, fec)
                listaTemporal.add(d)

            } while (cursor.moveToNext())
        }
        cursor.close()

        manejadorLista.refrescarLista(listaTemporal)
    }

    private fun abrirMenuDeAcciones(persona: DueñoMascota) {
        val opcionesDisponibles = arrayOf("Editar Datos", "Borrar del Sistema")
        val dialog = AlertDialog.Builder(requireContext())
        dialog.setTitle("Acciones para " + persona.nombres)
        dialog.setItems(opcionesDisponibles) { _, posicion ->
            if (posicion == 0) {
                irAEditar(persona)
            } else if (posicion == 1) {
                confirmarBorrado(persona)
            }
        }
        dialog.setNegativeButton("Cancelar", null)
        dialog.show()
    }

    private fun irAEditar(persona: DueñoMascota) {
        // Pasar ID con Bundle
        val bundle = Bundle()
        bundle.putInt("id_cliente", persona.id)

        // Navegar a edición
        findNavController().navigate(R.id.action_clientesFragment_to_editarClienteFragment, bundle)
    }

    private fun confirmarBorrado(persona: DueñoMascota) {
        val aviso = AlertDialog.Builder(requireContext())
        aviso.setTitle("¡Atención!")
        aviso.setMessage("¿Estás seguro de quitar a " + persona.nombres + " de la base de datos?")
        aviso.setPositiveButton("Sí, quitar") { _, _ ->
            val funciono = bd.eliminarCliente(persona.id)
            if (funciono) {
                Toast.makeText(requireContext(), "Dueño eliminado correctamente", Toast.LENGTH_SHORT).show()
                cargarDatosDeClientes()
            }
        }
        aviso.setNegativeButton("No", null)
        aviso.show()
    }

    override fun onResume() {
        super.onResume()
        cargarDatosDeClientes()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}