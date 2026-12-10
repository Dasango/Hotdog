package com.example.hotdog.feature.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.hotdog.feature.auth.databinding.FragmentRegistroBinding
import kotlinx.coroutines.launch

class RegistroFragment : Fragment() {

    private var _binding: FragmentRegistroBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentRegistroBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.botonRegistrar.setOnClickListener { registrar() }
        binding.botonVolverLogin.setOnClickListener {
            (requireActivity() as AuthNavegacion).volverALogin()
        }
    }

    private fun registrar() {
        val nombre = binding.inputNombre.text.toString().trim()
        val password = binding.inputPassword.text.toString()
        val confirmar = binding.inputConfirmar.text.toString()
        limpiarErrores()
        if (nombre.isEmpty() || password.isEmpty() || confirmar.isEmpty()) return
        if (password != confirmar) {
            binding.campoConfirmar.error = getString(R.string.registro_no_coinciden)
            return
        }

        val registrarUsuario = (requireActivity().application as AuthDependencias).registrarUsuario
        cargando(true)
        viewLifecycleOwner.lifecycleScope.launch {
            val usuario = runCatching { registrarUsuario(nombre, password) }.getOrNull()
            cargando(false)
            if (usuario != null) {
                (requireActivity() as AuthNavegacion).alIniciarSesion()
            } else {
                binding.campoNombre.error = getString(R.string.registro_nombre_ocupado)
            }
        }
    }

    private fun limpiarErrores() {
        binding.campoNombre.error = null
        binding.campoConfirmar.error = null
    }

    private fun cargando(activo: Boolean) {
        binding.cargando.isVisible = activo
        binding.botonRegistrar.isEnabled = !activo
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}