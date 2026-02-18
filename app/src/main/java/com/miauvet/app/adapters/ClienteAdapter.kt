package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemClienteBinding

// Esta clase guarda los datos personales de los dueños de los pacientes
data class DueñoMascota(
    val id: Int,
    val nombres: String,
    val apellidos: String,
    val dni: String,
    val telefono: String,
    val direccion: String,
    val fechaRegistro: String
)

class ClienteAdapter(
    private var listaDeDuenios: List<DueñoMascota>,
    private val alElegirOpcion: (DueñoMascota) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ViewHolder>() {

    // Clase para manejar los elementos visuales de la fila
    class ViewHolder(val binding: ItemClienteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Inflamos el diseño de la fila de clientes
        val vBinding = ItemClienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(vBinding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Sacamos el dueño de la posición que toca
        val persona = listaDeDuenios[position]
        
        // Ponemos su información en los textos de la interfaz
        holder.binding.tvNombreCliente.text = persona.nombres + " " + persona.apellidos
        holder.binding.tvDniTelefono.text = "DNI: " + persona.dni + " | Tel: " + persona.telefono
        holder.binding.tvDireccion.text = "Dirección: " + persona.direccion
        
        // Configuramos el botón de los tres puntos
        holder.binding.btnOpciones.setOnClickListener { 
            alElegirOpcion(persona) 
        }
    }

    override fun getItemCount(): Int {
        // Devolvemos el total de dueños en la lista
        return listaDeDuenios.size
    }

    fun refrescarLista(nuevaLista: List<DueñoMascota>) {
        // Actualizamos los datos y volvemos a pintar la lista
        this.listaDeDuenios = nuevaLista
        notifyDataSetChanged()
    }
}
