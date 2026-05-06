package com.example.actividad4.ui.main.perfil

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.request.CachePolicy
import coil.transform.CircleCropTransformation
import com.example.actividad4.R
import com.example.actividad4.repository.UsuarioRepository
import com.example.actividad4.ui.main.perfil.EditarPerfilFragment
import kotlinx.coroutines.launch

class PerfilFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_perfil, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivFoto = view.findViewById<ImageView>(R.id.iv_foto_perfil)
        val tvNombre = view.findViewById<TextView>(R.id.tv_perfil_nombre)
        val tvRol = view.findViewById<TextView>(R.id.tv_perfil_rol)
        val tvCorreo = view.findViewById<TextView>(R.id.tv_perfil_correo)
        val btnEditar = view.findViewById<Button>(R.id.btn_editar_perfil)

        // 🔹 Cargar datos del usuario
        lifecycleScope.launch {
            val usuario = UsuarioRepository.obtenerUsuario()

            if (usuario != null) {

                tvNombre.text = "${usuario.nombres} ${usuario.apellidos}"
                tvCorreo.text = usuario.correo ?: "Sin correo"
                tvRol.text = usuario.rol.replaceFirstChar { it.uppercase() }

                // 🔥 Cargar imagen con COIL
                if (!usuario.foto_url.isNullOrEmpty()) {

                    val urlConTimestamp =
                        "${usuario.foto_url}?t=${System.currentTimeMillis()}"

                    ivFoto.load(urlConTimestamp) {
                        transformations(CircleCropTransformation())

                        placeholder(R.mipmap.ic_launcher_round)
                        error(R.mipmap.ic_launcher_round)

                        // 🔥 IMPORTANTE para evitar caché viejo
                        memoryCachePolicy(CachePolicy.DISABLED)
                        diskCachePolicy(CachePolicy.DISABLED)
                    }

                } else {
                    ivFoto.setImageResource(R.mipmap.ic_launcher_round)
                }

            } else {
                Toast.makeText(
                    requireContext(),
                    "Error al cargar perfil",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // 🔹 Ir a editar perfil
        btnEditar.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.contenedor, EditarPerfilFragment())
                .addToBackStack(null)
                .commit()
        }
    }
}