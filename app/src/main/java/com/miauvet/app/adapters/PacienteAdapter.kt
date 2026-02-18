package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemPacienteBinding

// Clase sencilla para guardar los datos de cada gatito
data class Paciente(
    val id: Int,
    val nombre: String,
    val raza: String,
    val edad: String,
    val peso: String,
    val duenio: String
)

class PacienteAdapter(
    private var listaDePacientes: List<Paciente>,
    private val alTocarOpciones: (Paciente) -> Unit
) : RecyclerView.Adapter<PacienteAdapter.ViewHolder>() {

    // Clase que sostiene la vista de cada fila para que sea rápido cargar la lista
    class ViewHolder(val binding: ItemPacienteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Inflamos el diseño de la fila usando View Binding
        val viewBinding = ItemPacienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(viewBinding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Obtenemos el paciente de la posición actual
        val elGatito = listaDePacientes[position]
        
        // Ponemos los datos del gatito en los textos de la interfaz
        holder.binding.tvNombreMascota.text = elGatito.nombre
        holder.binding.tvRazaEdad.text = elGatito.raza + " • " + elGatito.edad + " años"
        holder.binding.tvDuenio.text = "Dueño: " + elGatito.duenio
        
        // Configuramos la acción al tocar el botón de opciones
        holder.binding.btnOpciones.setOnClickListener { 
            alTocarOpciones(elGatito) 
        }
    }

    override fun getItemCount(): Int {
        // Decimos cuántos elementos tiene la lista en total
        return listaDePacientes.size
    }

    fun updateData(nuevaLista: List<Paciente>) {
        // Actualizamos la lista completa y le avisamos al RecyclerView que la dibuje de nuevo
        this.listaDePacientes = nuevaLista
        notifyDataSetChanged()
    }
}
