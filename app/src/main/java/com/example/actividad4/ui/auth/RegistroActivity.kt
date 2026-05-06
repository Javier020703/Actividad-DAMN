package com.example.actividad4.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.actividad4.R
import com.example.actividad4.repository.UsuarioRepository
import com.example.actividad4.ui.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class RegistroActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etApellido: EditText
    private lateinit var etCorreo: EditText
    private lateinit var etPassword: EditText
    private lateinit var etRePassword: EditText
    private lateinit var checkTerminos: CheckBox
    private lateinit var btnRegistro: Button
    private lateinit var txtIrLogin: TextView

    private val client = SupabaseClient.client

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        etNombre = findViewById(R.id.etNombre)
        etApellido = findViewById(R.id.etApellido)
        etCorreo = findViewById(R.id.etCorreo)
        etPassword = findViewById(R.id.etClaveRegistro)
        etRePassword = findViewById(R.id.etConfirmarClave)
        checkTerminos = findViewById(R.id.checkTerminos)
        btnRegistro = findViewById(R.id.btnRegistro)
        txtIrLogin = findViewById(R.id.txtIrLogin)

        btnRegistro.setOnClickListener {
            registrarUsuario()
        }

        txtIrLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun registrarUsuario() {

        val nombre = etNombre.text.toString().trim()
        val apellido = etApellido.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val repassword = etRePassword.text.toString().trim()

        if (nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty()
            || password.isEmpty() || repassword.isEmpty()
        ) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password != repassword) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        if (!checkTerminos.isChecked) {
            Toast.makeText(this, "Debes aceptar los términos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {

                // 🔐 1. Registro en AUTH
                client.auth.signUpWith(Email) {
                    email = correo
                    this.password = password

                    // 🔥 metadata (como hizo la profe)
                    data = buildJsonObject {
                        put("nombres", nombre)
                        put("apellidos", apellido)
                    }
                }

                // 🧠 2. Obtener ID del usuario
                val userId = client.auth.currentUserOrNull()?.id ?: ""

                // 🔥 3. Guardar en TABLA usuarios usando Repository
                UsuarioRepository.insertarUsuario(
                    userId,
                    nombre,
                    apellido,
                    correo
                )

                runOnUiThread {
                    Toast.makeText(
                        this@RegistroActivity,
                        "Registro exitoso",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(Intent(this@RegistroActivity, LoginActivity::class.java))
                    finish()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this@RegistroActivity,
                        "Error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}