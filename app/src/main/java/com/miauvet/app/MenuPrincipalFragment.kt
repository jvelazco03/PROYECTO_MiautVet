package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.miauvet.app.databinding.FragmentMenuPrincipalBinding

class MenuPrincipalFragment : Fragment() {

    private var _binding: FragmentMenuPrincipalBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuPrincipalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        configurarBotones()
    }

    private fun configurarBotones() {
        // 1. Botón Veterinarios
        binding.cardVeterinarios.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_veterinariosFragment)
        }

        // 2. Botón Dueños (Clientes)
        binding.cardClientes.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_clientesFragment)
        }

        // 3. Botón Pacientes (Gatitos)
        binding.cardPacientes.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_pacientesFragment)
        }

        // 4. Botón Consultas
        binding.cardConsultas.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_consultasFragment)
        }

        // 5. Botón Salir
        binding.btnSalir.setOnClickListener {
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}