package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.miauvet.app.database.VeterinarioDao
import com.miauvet.app.databinding.FragmentEditarVeterinarioBinding // Binding generado
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EditarVeterinarioFragment : Fragment() {

    private var _binding: FragmentEditarVeterinarioBinding? = null
    private val binding get() = _binding!!

    private lateinit var dao: VeterinarioDao
    private var idVetAEditar = -1
    private var fechaOriginal = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditarVeterinarioBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dao = VeterinarioDao(requireContext())

        // Obtenemos argumento del Bundle
        idVetAEditar = arguments?.getInt("id_veterinario") ?: -1

        if (idVetAEditar == -1) {
            Toast.makeText(requireContext(), "Error al cargar veterinario", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
            return
        }

        // Llenamos el Spinner manualmente si el XML no usa 'entries' (o para asegurar que cargue antes de seleccionar)
        // Pero como usamos @array/estados_veterinario en el XML, ya está lleno automáticamente.

        cargarDatosVeterinario()

        binding.btnGuardar.setOnClickListener {
            guardarCambios()
        }
        binding.btnCancelar.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun cargarDatosVeterinario() {
        val cursor = dao.listarVeterinarios()
        if (cursor.moveToFirst()) {
            var encontrado = false
            do {
                if (cursor.getInt(cursor.getColumnIndexOrThrow("id_veterinario")) == idVetAEditar) {
                    binding.etNombres.setText(cursor.getString(cursor.getColumnIndexOrThrow("nombres")))
                    binding.etApellidos.setText(cursor.getString(cursor.getColumnIndexOrThrow("apellidos")))
                    binding.etEspecialidad.setText(cursor.getString(cursor.getColumnIndexOrThrow("especialidad")))

                    val estado = cursor.getString(cursor.getColumnIndexOrThrow("estado"))

                    // Buscar índice en el Spinner
                    for (i in 0 until binding.spEstado.count) {
                        if (binding.spEstado.getItemAtPosition(i).toString() == estado) {
                            binding.spEstado.setSelection(i)
                            break
                        }
                    }

                    fechaOriginal = cursor.getString(cursor.getColumnIndexOrThrow("fecha_ingreso"))
                    encontrado = true
                }
            } while (cursor.moveToNext() && !encontrado)
        }
        cursor.close()
    }

    private fun guardarCambios() {
        val nom = binding.etNombres.text.toString().trim()
        val ape = binding.etApellidos.text.toString().trim()
        val esp = binding.etEspecialidad.text.toString().trim()
        val est = binding.spEstado.selectedItem.toString()

        if (nom.isEmpty() || ape.isEmpty() || esp.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (fechaOriginal.isEmpty()) {
            fechaOriginal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        }

        val exito = dao.actualizarVeterinario(idVetAEditar, nom, ape, esp, est, fechaOriginal)

        if (exito) {
            Toast.makeText(requireContext(), "Actualizado correctamente", Toast.LENGTH_SHORT).show()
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