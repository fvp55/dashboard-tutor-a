package com.example.plataforma_final

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.example.plataforma_final.databinding.ActivityHome2Binding
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.example.plataforma_final.ui.EstadisticasActivity
import com.example.plataforma_final.ui.compose.MainActivity

class home2 : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityHome2Binding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityHome2Binding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarHome2.toolbar)

        // Acción del botón flotante (opcional)
        binding.appBarHome2.fab.setOnClickListener { view ->
            Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                .setAction("Action", null)
                .setAnchorView(R.id.fab).show()
        }

        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        val navController = findNavController(R.id.nav_host_fragment_content_home2)

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_home, R.id.nav_estadisticas, R.id.nav_slideshow
            ), drawerLayout
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)

        // ⚙️ Muy importante: asignamos el listener para los clicks del menú
        navView.setNavigationItemSelectedListener(this)

        // 🧠 Cargar los datos del usuario guardados
        val sharedPref = getSharedPreferences("user_session", MODE_PRIVATE)
        val nombre = sharedPref.getString("nombre", "Usuario")
        val email = sharedPref.getString("email", "email@dominio.com")
        val rol = sharedPref.getString("rol", "Rol desconocido")

        // Referencias al header del Navigation Drawer
        val headerView = navView.getHeaderView(0)
        val txtNombre = headerView.findViewById<TextView>(R.id.nav_header_title)
        val txtEmail = headerView.findViewById<TextView>(R.id.nav_header_subtitle)
        val txtRol = headerView.findViewById<TextView>(R.id.nav_header_role)

        // Asignar los valores
        txtNombre.text = nombre
        txtEmail.text = email
        txtRol.text = rol
    }

    // Menú superior (no el lateral)
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.home2, menu)
        return true
    }

    // 🔹 Aquí manejamos el clic en el menú lateral (incluye el logout)
    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home -> {
                // 🚀 Abrir MainActivity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_estadisticas -> {
                // 🚀 Abrir la Activity de Estadísticas
                val intent = Intent(this, EstadisticasActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_slideshow -> {
                // 🚀 También abrir MainActivity (reutilizando slideshow)
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }
            R.id.nav_logout -> {
                // 🧹 Limpiar sesión
                val sharedPrefs = getSharedPreferences("user_session", MODE_PRIVATE)
                sharedPrefs.edit().clear().apply()

                // 🔁 Redirigir al login
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }

        // Cerrar el menú después de hacer clic
        val drawerLayout = findViewById<DrawerLayout>(R.id.drawer_layout)
        drawerLayout.closeDrawers()
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_home2)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}