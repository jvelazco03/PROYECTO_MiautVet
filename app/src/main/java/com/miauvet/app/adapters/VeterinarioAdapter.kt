package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemVeterinarioBinding

// Clase para representar a cada veterinario de la clínica
data class Veterinario(
    val id: Int,
    val nombres: String,
    val apellidos: String,
    val especialidad: String,
    val estado: String,
    val fechaIngreso: String
)

class VeterinarioAdapter(
    private var listaVeterinarios: List<Veterinario>,
    private val alTocarOpciones: (Veterinario) -> Unit
) : RecyclerView.Adapter<VeterinarioAdapter.ViewHolder>() {

    // Clase que guarda los componentes visuales de cada fila
    class ViewHolder(val binding: ItemVeterinarioBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Creamos la vista de la fila usando View Binding
        val binder = ItemVeterinarioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binder)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Sacamos el veterinario de la posición actual de la lista
        val vet = listaVeterinarios[position]
        
        // Colocamos los datos en las etiquetas de texto
        holder.binding.tvNombreVeterinario.text = vet.nombres + " " + vet.apellidos
        holder.binding.tvEspecialidad.text = "Especialidad: " + vet.especialidad
        holder.binding.tvEstado.text = "Estado: " + vet.estado
        
        // Cuando toquen los tres puntos, avisamos qué veterinario es
        holder.binding.btnOpciones.setOnClickListener { 
            alTocarOpciones(vet) 
        }
    }

    override fun getItemCount(): Int {
        // Retornamos el tamaño de la lista
        return listaVeterinarios.size
    }

    fun actualizarLista(nuevaLista: List<Veterinario>) {
        // Cambiamos los datos y refrescamos la pantalla
        this.listaVeterinarios = nuevaLista
        notifyDataSetChanged()
    }
}
