package com.example.hotdog.feature.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.hotdog.feature.auth.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.botonEntrar.setOnClickListener { entrar() }
        binding.botonCrearCuenta.setOnClickListener {
            (requireActivity() as AuthNavegacion).abrirRegistro()
        }
    }

    private fun entrar() {
        val nombre = binding.inputNombre.text.toString().trim()
        val password = binding.inputPassword.text.toString()
        if (nombre.isEmpty() || password.isEmpty()) return

        val iniciarSesion = (requireActivity().application as AuthDependencias).iniciarSesion
        cargando(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val usuario = runCatching { iniciarSesion(nombre, password) }.getOrNull()
            cargando(false)
            if (usuario != null) {
                (requireActivity() as AuthNavegacion).alIniciarSesion()
            } else {
                binding.campoPassword.error = getString(R.string.login_error)
            }
        }
    }

    private fun cargando(activo: Boolean) {
        binding.cargando.isVisible = activo
        binding.botonEntrar.isEnabled = !activo
        binding.campoPassword.error = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}