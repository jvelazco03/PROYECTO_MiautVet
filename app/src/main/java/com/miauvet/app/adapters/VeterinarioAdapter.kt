package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemVeterinarioBinding
import com.miauvet.app.domain.model.Veterinario

class VeterinarioAdapter(
    private var listaVeterinarios: List<Veterinario>,
    private val alTocarOpciones: (Veterinario) -> Unit
) : RecyclerView.Adapter<VeterinarioAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemVeterinarioBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binder = ItemVeterinarioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binder)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val vet = listaVeterinarios[position]
        holder.binding.tvNombreVeterinario.text = vet.nombreCompleto
        holder.binding.tvEspecialidad.text = "Especialidad: ${vet.especialidad}"
        holder.binding.tvEstado.text = "Estado: ${vet.estado}"
        holder.binding.btnOpciones.setOnClickListener { alTocarOpciones(vet) }
    }

    override fun getItemCount(): Int = listaVeterinarios.size

    fun actualizarLista(nuevaLista: List<Veterinario>) {
        listaVeterinarios = nuevaLista
        notifyDataSetChanged()
    }
}
