package com.example.actividad4.ui.main.perfil

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.actividad4.R
import com.example.actividad4.repository.UsuarioRepository
import com.example.actividad4.ui.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import java.io.File

class EditarPerfilFragment : Fragment(R.layout.fragment_editar_perfil) {

    private var uriFotoSeleccionada: Uri? = null
    private lateinit var ivFoto: ImageView
    private lateinit var archivoTemp: File

    // 📷 PERMISO
    private val permisoCamaraLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) abrirCamara()
            else Toast.makeText(requireContext(), "Permiso de cámara requerido", Toast.LENGTH_SHORT).show()
        }

    // 📷 CÁMARA
    private val camaraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
            if (ok) {
                uriFotoSeleccionada = Uri.fromFile(archivoTemp)
                ivFoto.load(uriFotoSeleccionada) {
                    transformations(CircleCropTransformation())
                }
            }
        }

    // 🖼 GALERÍA
    private val galeriaLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                uriFotoSeleccionada = it
                ivFoto.load(it) {
                    transformations(CircleCropTransformation())
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etNombres = view.findViewById<EditText>(R.id.etNombres)
        val etApellidos = view.findViewById<EditText>(R.id.etApellidos)
        val etCorreo = view.findViewById<EditText>(R.id.etCorreo)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val etRePassword = view.findViewById<EditText>(R.id.etRePassword)
        val btnGuardar = view.findViewById<Button>(R.id.btnGuardar)

        ivFoto = view.findViewById(R.id.iv_editar_foto)
        val btnFoto = view.findViewById<ImageView>(R.id.iv_camara_icon)

        // 🔹 Cargar datos actuales
        lifecycleScope.launch {
            val user = UsuarioRepository.obtenerUsuario()

            user?.let {
                etNombres.setText(it.nombres)
                etApellidos.setText(it.apellidos)
                etCorreo.setText(it.correo ?: "")

                if (!it.foto_url.isNullOrEmpty()) {
                    ivFoto.load(it.foto_url) {
                        transformations(CircleCropTransformation())
                    }
                }
            }
        }

        // 📷 Click foto
        btnFoto.setOnClickListener {
            mostrarOpcionesFoto()
        }

        // 💾 Guardar
        btnGuardar.setOnClickListener {

            val nombres = etNombres.text.toString().trim()
            val apellidos = etApellidos.text.toString().trim()
            val correo = etCorreo.text.toString().trim()
            val pass = etPassword.text.toString()
            val repass = etRePassword.text.toString()

            if (nombres.isEmpty() || apellidos.isEmpty() || correo.isEmpty()) {
                Toast.makeText(requireContext(), "Completa los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (pass.isNotEmpty() && pass != repass) {
                Toast.makeText(requireContext(), "Contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                try {

                    // 📤 subir foto
                    var fotoUrl: String? = null
                    uriFotoSeleccionada?.let {
                        fotoUrl = UsuarioRepository.subirFotoPerfil(requireContext(), it)
                    }

                    // 💾 actualizar perfil
                    UsuarioRepository.actualizarPerfil(
                        nombres,
                        apellidos,
                        correo,
                        fotoUrl
                    )

                    // 🔐 actualizar contraseña
                    if (pass.isNotEmpty()) {
                        SupabaseClient.client.auth.updateUser {
                            password = pass
                        }
                    }

                    activity?.runOnUiThread {
                        Toast.makeText(requireContext(), "Perfil actualizado", Toast.LENGTH_SHORT).show()
                        parentFragmentManager.popBackStack()
                    }

                } catch (e: Exception) {
                    activity?.runOnUiThread {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    // 📷 OPCIONES FOTO
    private fun mostrarOpcionesFoto() {
        val opciones = arrayOf("Tomar foto", "Galería")

        android.app.AlertDialog.Builder(requireContext())
            .setItems(opciones) { _, which ->
                when (which) {
                    0 -> verificarPermiso()
                    1 -> galeriaLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun verificarPermiso() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            abrirCamara()
        } else {
            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun abrirCamara() {
        val carpeta = File(requireContext().cacheDir, "images")
        carpeta.mkdirs()

        archivoTemp = File(carpeta, "temp.jpg")

        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            archivoTemp
        )

        camaraLauncher.launch(uri)
    }
}