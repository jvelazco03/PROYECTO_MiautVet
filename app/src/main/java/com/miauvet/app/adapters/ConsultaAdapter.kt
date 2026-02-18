package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemConsultaBinding

// Esta clase guarda los detalles de una consulta médica realizada
data class ConsultaMedica(
    val id: Int,
    val nombrePaciente: String,
    val nombreVeterinario: String,
    val motivo: String,
    val diagnostico: String,
    val precio: String,
    val fecha: String
)

class ConsultaAdapter(
    private var listaDeConsultas: List<ConsultaMedica>,
    private val alTocarOpciones: (ConsultaMedica) -> Unit
) : RecyclerView.Adapter<ConsultaAdapter.ViewHolder>() {

    // Clase para sostener la fila de cada consulta en la lista
    class ViewHolder(val binding: ItemConsultaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Preparamos el diseño de la fila con View Binding
        val viewBinding = ItemConsultaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(viewBinding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Sacamos la consulta según la fila que se está dibujando
        val consulta = listaDeConsultas[position]
        
        // Colocamos toda la información de la consulta en las etiquetas
        holder.binding.tvPacienteConsulta.text = "Paciente: " + consulta.nombrePaciente
        holder.binding.tvVetConsulta.text = "Atendido por: " + consulta.nombreVeterinario
        holder.binding.tvMotivoConsulta.text = "Motivo: " + consulta.motivo
        holder.binding.tvFechaPrecio.text = "Fecha: " + consulta.fecha + " | Costo: S/ " + consulta.precio
        
        // Configuramos la acción al tocar el botón de más opciones
        holder.binding.btnOpciones.setOnClickListener { 
            alTocarOpciones(consulta) 
        }
    }

    override fun getItemCount(): Int {
        // Indicamos la cantidad total de consultas registradas
        return listaDeConsultas.size
    }

    fun actualizarConsultas(nuevaLista: List<ConsultaMedica>) {
        // Reemplazamos los datos y refrescamos la vista de la lista
        this.listaDeConsultas = nuevaLista
        notifyDataSetChanged()
    }
}
