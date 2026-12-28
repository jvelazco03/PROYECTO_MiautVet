package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.miauvet.app.databinding.FragmentMenuPrincipalBinding
import kotlinx.coroutines.launch

class MenuPrincipalFragment : Fragment() {

    private var _binding: FragmentMenuPrincipalBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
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
        binding.cardVeterinarios.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_veterinariosFragment)
        }
        binding.cardClientes.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_clientesFragment)
        }
        binding.cardPacientes.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_pacientesFragment)
        }
        binding.cardConsultas.setOnClickListener {
            findNavController().navigate(R.id.action_menuPrincipalFragment_to_consultasFragment)
        }
        binding.btnSalir.text = getString(R.string.btn_cerrar_sesion)
        binding.btnSalir.setOnClickListener {
            binding.btnSalir.isEnabled = false
            val authRepository = (requireActivity().application as MiauVetApplication).container.authRepository
            viewLifecycleOwner.lifecycleScope.launch {
                authRepository.logout()
                if (isAdded) {
                    findNavController().navigate(R.id.action_menuPrincipalFragment_to_loginFragment)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
