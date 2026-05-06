package com.example.actividad4.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.example.actividad4.R
import com.example.actividad4.repository.UsuarioRepository
import com.example.actividad4.ui.SupabaseClient
import com.example.actividad4.ui.main.MainActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.builtin.IDToken
import kotlinx.coroutines.launch
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat

class LoginActivity : AppCompatActivity() {

    private lateinit var etUsuario: EditText
    private lateinit var etClave: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnGoogle: LinearLayout
    private lateinit var txtRegistro: TextView
    private lateinit var txtRecuperar: TextView
    private lateinit var btnHuella: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        etUsuario = findViewById(R.id.etUsuarioLogin)
        etClave = findViewById(R.id.etClaveLogin)
        btnLogin = findViewById(R.id.btnLoginIngresar)
        btnGoogle = findViewById(R.id.btnGoogleLogin)
        txtRegistro = findViewById(R.id.txtRegistrarseLogin)
        txtRecuperar = findViewById(R.id.txtRecuperarContrasena)
        btnHuella = findViewById(R.id.btnHuella)

        btnLogin.setOnClickListener { loginEmail() }
        btnGoogle.setOnClickListener { iniciarSesionConGoogle() }
        btnHuella.setOnClickListener { loginHuella() }

        txtRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    // ---------------- EMAIL ----------------
    private fun loginEmail() {

        val correo = etUsuario.text.toString().trim()
        val password = etClave.text.toString().trim()

        if (correo.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Completa los campos", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    email = correo
                    this.password = password
                }

                irMain()

            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Error login", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // ---------------- GOOGLE ----------------
    private fun iniciarSesionConGoogle() {

        lifecycleScope.launch {
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId("1004504977739-j6mgl3lgaq07111lciviod8m72dsmkh2.apps.googleusercontent.com")
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val credentialManager = CredentialManager.create(this@LoginActivity)
                val result = credentialManager.getCredential(this@LoginActivity, request)

                val credential = GoogleIdTokenCredential.createFrom(result.credential.data)

                // 🔐 Login en Supabase
                SupabaseClient.client.auth.signInWith(IDToken) {
                    idToken = credential.idToken
                    provider = Google
                }

                // 🔥 AQUÍ VA LA LÓGICA DE LA PROFE
                val user = SupabaseClient.client.auth.currentUserOrNull()

                if (user != null) {

                    val existe = UsuarioRepository.existeUsuario(user.id)

                    if (!existe) {

                        val nombreCompleto = user.userMetadata
                            ?.get("full_name")
                            ?.toString()
                            ?.replace("\"", "") ?: ""

                        val partes = nombreCompleto.split(" ")

                        val nombres = partes.firstOrNull() ?: ""
                        val apellidos = partes.drop(1).joinToString(" ")

                        val correoGoogle = user.email ?: ""

                        UsuarioRepository.insertarUsuario(
                            user.id,
                            nombres,
                            apellidos,
                            correoGoogle
                        )
                    }
                }

                irMain()

            } catch (e: Exception) {
                Toast.makeText(
                    this@LoginActivity,
                    "Error Google: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // ---------------- HUELLA ----------------
    private fun loginHuella() {

        val biometricManager = BiometricManager.from(this)

        if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            != BiometricManager.BIOMETRIC_SUCCESS
        ) {
            Toast.makeText(this, "No disponible", Toast.LENGTH_SHORT).show()
            return
        }

        val executor = ContextCompat.getMainExecutor(this)

        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    irMain()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    Toast.makeText(this@LoginActivity, "Error huella", Toast.LENGTH_SHORT).show()
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Login biométrico")
            .setSubtitle("Usa tu huella")
            .setNegativeButtonText("Cancelar")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    private fun irMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}