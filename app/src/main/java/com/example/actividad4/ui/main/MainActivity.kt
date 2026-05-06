package com.example.actividad4.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.example.actividad4.R
import com.example.actividad4.repository.UsuarioRepository
import com.example.actividad4.ui.SupabaseClient
import com.example.actividad4.ui.auth.LoginActivity
import com.example.actividad4.ui.main.admin.AdminFragment
import com.example.actividad4.ui.main.perfil.PerfilFragment
import com.example.actividad4.ui.main.productos.CarritoFragment
import com.example.actividad4.ui.main.productos.CatalogoFragment
import com.example.actividad4.ui.main.productos.HomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val drawer = findViewById<DrawerLayout>(R.id.drawerLayout)
        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)

        // 🔥 IMPORTANTE: configurar menú por rol
        configurarMenuPorRol(navigationView.menu)

        // abrir drawer
        btnMenu.setOnClickListener {
            drawer.open()
        }

        // fragment inicial
        cambiarFragment(HomeFragment())

        // bottom navigation
        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> cambiarFragment(HomeFragment())
                R.id.nav_catalogo -> cambiarFragment(CatalogoFragment())
                R.id.nav_carrito -> cambiarFragment(CarritoFragment())
                R.id.nav_perfil -> cambiarFragment(PerfilFragment())
            }
            true
        }

        // menú lateral
        navigationView.setNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.nav_inicio -> cambiarFragment(HomeFragment())
                R.id.nav_productos -> cambiarFragment(CatalogoFragment())
                R.id.nav_perfil -> cambiarFragment(PerfilFragment())
                R.id.nav_admin -> cambiarFragment(AdminFragment())
                R.id.nav_logout -> cerrarSesion()
            }

            drawer.close()
            true
        }
    }

    // 🔥 FUNCIÓN DE LA PROFE (CORREGIDA)
    private fun configurarMenuPorRol(menu: Menu) {

        lifecycleScope.launch {
            val rol = UsuarioRepository.obtenerRolActual()

            runOnUiThread {

                when (rol) {

                    "admin" -> {
                        menu.findItem(R.id.nav_gadmin)?.isVisible = true
                        menu.findItem(R.id.nav_users)?.isVisible = true
                    }

                    "vendedor" -> {
                        menu.findItem(R.id.nav_gadmin)?.isVisible = true
                        menu.findItem(R.id.nav_users)?.isVisible = false
                    }

                    else -> { // cliente
                        menu.findItem(R.id.nav_gadmin)?.isVisible = false
                        menu.findItem(R.id.nav_users)?.isVisible = false
                    }
                }
            }
        }
    }

    private fun cambiarFragment(fragment: androidx.fragment.app.Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, fragment)
            .commit()
    }

    private fun cerrarSesion() {
        lifecycleScope.launch {
            try {
                SupabaseClient.client.auth.signOut()

                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Sesión cerrada", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                    finish()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Error al cerrar sesión", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}