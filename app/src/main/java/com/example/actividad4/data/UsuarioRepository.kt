package com.example.actividad4.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.actividad4.ui.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@OptIn(kotlinx.serialization.InternalSerializationApi::class)
object UsuarioRepository {

    @Serializable
    data class UsuarioData(
        val id: String,
        val nombres: String,
        val apellidos: String,
        val correo: String? = null,
        val rol: String = "cliente",
        val foto_url: String? = null
    )

    // 🔍 Verificar si existe usuario
    suspend fun existeUsuario(userId: String): Boolean {
        return try {
            val resultado = SupabaseClient.client
                .postgrest["usuarios"]
                .select(Columns.raw("id")) {
                    filter { eq("id", userId) }
                }
                .decodeList<Map<String, String>>()

            resultado.isNotEmpty()
        } catch (e: Exception) {
            false
        }
    }

    // ➕ Insertar usuario
    suspend fun insertarUsuario(
        id: String,
        nombres: String,
        apellidos: String,
        correo: String
    ) {
        SupabaseClient.client
            .postgrest["usuarios"]
            .insert(
                UsuarioData(
                    id = id,
                    nombres = nombres,
                    apellidos = apellidos,
                    correo = correo
                )
            )
    }

    // 👤 Obtener usuario actual
    suspend fun obtenerUsuario(): UsuarioData? {
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return null

        return try {
            val resultado = SupabaseClient.client
                .postgrest["usuarios"]
                .select {
                    filter { eq("id", userId) }
                }
                .decodeList<UsuarioData>()

            Log.d("DEBUG_USER", "Usuario: $resultado")

            resultado.firstOrNull()

        } catch (e: Exception) {
            Log.e("DEBUG_USER", "Error: ${e.message}")
            null
        }
    }

    // 🎭 Obtener rol actual
    suspend fun obtenerRolActual(): String {
        return try {
            val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return "cliente"

            val resultado = SupabaseClient.client
                .postgrest["usuarios"]
                .select {
                    filter { eq("id", userId) }
                }
                .decodeList<UsuarioData>()

            resultado.firstOrNull()?.rol ?: "cliente"

        } catch (e: Exception) {
            "cliente"
        }
    }

    // 🔄 ACTUALIZAR PERFIL
    suspend fun actualizarPerfil(
        nombres: String,
        apellidos: String,
        correo: String,
        fotoUrl: String? = null
    ) {
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return

        val datos = buildJsonObject {
            put("nombres", nombres)
            put("apellidos", apellidos)
            put("correo", correo)
            if (fotoUrl != null) put("foto_url", fotoUrl)
        }

        SupabaseClient.client.postgrest["usuarios"]
            .update(datos) {
                filter { eq("id", userId) }
            }
    }

    // 📸 SUBIR FOTO (CLAVE DEL PROYECTO)
    suspend fun subirFotoPerfil(
        contexto: Context,
        uri: Uri
    ): String {

        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return ""

        try {
            Log.d("DEBUG_FOTO", "Uri: $uri")

            val bytes = if (uri.scheme == "content") {
                contexto.contentResolver.openInputStream(uri)?.readBytes()
            } else {
                java.io.File(uri.path!!).readBytes()
            } ?: return ""

            Log.d("DEBUG_FOTO", "Bytes: ${bytes.size}")

            val rutaArchivo = "perfil_$userId.jpg"

            // subir a storage
            SupabaseClient.client.storage["avatars"]
                .upload(
                    path = rutaArchivo,
                    data = bytes
                ) {
                    upsert = true
                }

            // obtener URL pública
            val url = SupabaseClient.client.storage["avatars"]
                .publicUrl(rutaArchivo)

            Log.d("DEBUG_FOTO", "URL: $url")

            return url

        } catch (e: Exception) {
            Log.e("DEBUG_FOTO", "Error: ${e.message}")
            return ""
        }
    }
}