package com.miauvet.app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.miauvet.app.databinding.FragmentLoginBinding // Asegúrate de que el XML se llame fragment_login

class LoginFragment : Fragment() {

    // Variable de binding para Fragments (manejo de nulidad para evitar fugas de memoria)
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflamos el layout 'fragment_login.xml'
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Configuramos la acción del botón de ingreso
        configurarBotonIngreso()
    }

    private fun configurarBotonIngreso() {
        // Al tocar el botón, verificamos las credenciales
        binding.btnIngresar.setOnClickListener {
            val usuario = binding.etUsuario.text.toString().trim()
            val clave = binding.etClave.text.toString().trim()

            // Cotejamos que no haya campos vacíos
            if (usuario == "" || clave == "") {
                // 'requireContext()' reemplaza a 'this' en Fragments
                Toast.makeText(requireContext(), "Por favor, ingresa tu usuario y contraseña", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validación sencilla
            if (usuario.length > 2 && clave.length >= 4) {
                irAlMenuPrincipal()
            } else {
                Toast.makeText(requireContext(), "Usuario o clave muy corta", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun irAlMenuPrincipal() {
        // NAVEGACIÓN NUEVA: Usamos Navigation Component
        // Nota: R.id.action_loginFragment_to_menuPrincipalFragment se creará cuando hagamos el Grafo.
        // Si te marca error rojo aquí ahora mismo, es normal hasta que creemos el nav_graph.xml
        findNavController().navigate(R.id.action_loginFragment_to_menuPrincipalFragment)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Limpiamos el binding al destruir la vista del fragment
        _binding = null
    }
}