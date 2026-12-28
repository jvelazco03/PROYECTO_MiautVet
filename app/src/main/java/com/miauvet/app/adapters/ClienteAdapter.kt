package com.miauvet.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.miauvet.app.databinding.ItemClienteBinding
import com.miauvet.app.domain.model.Cliente

class ClienteAdapter(
    private var listaDeDuenios: List<Cliente>,
    private val alElegirOpcion: (Cliente) -> Unit
) : RecyclerView.Adapter<ClienteAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemClienteBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val vBinding = ItemClienteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(vBinding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val persona = listaDeDuenios[position]
        holder.binding.tvNombreCliente.text = persona.nombreCompleto
        holder.binding.tvDniTelefono.text = "DNI: ${persona.dni} | Tel: ${persona.telefono}"
        holder.binding.tvDireccion.text = "Dirección: ${persona.direccion}"
        holder.binding.btnOpciones.setOnClickListener { alElegirOpcion(persona) }
    }

    override fun getItemCount(): Int = listaDeDuenios.size

    fun refrescarLista(nuevaLista: List<Cliente>) {
        listaDeDuenios = nuevaLista
        notifyDataSetChanged()
    }
}
