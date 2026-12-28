package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemPacienteBinding
import com.miauvet.app.domain.model.Paciente

class PacienteAdapter(
    private var listaDePacientes: List<Paciente>,
    private val alTocarOpciones: (Paciente) -> Unit
) : RecyclerView.Adapter<PacienteAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPacienteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val viewBinding = ItemPacienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(viewBinding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val paciente = listaDePacientes[position]
        holder.binding.tvNombreMascota.text = paciente.nombre
        holder.binding.tvRazaEdad.text = "${paciente.raza} • ${paciente.edad} años"
        holder.binding.tvDuenio.text = "Dueño: ${paciente.nombreDuenio}"
        holder.binding.btnOpciones.setOnClickListener { alTocarOpciones(paciente) }
    }

    override fun getItemCount(): Int = listaDePacientes.size

    fun updateData(nuevaLista: List<Paciente>) {
        listaDePacientes = nuevaLista
        notifyDataSetChanged()
    }
}
