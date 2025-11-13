package com.example.plataforma_final

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sharedPref = getSharedPreferences("user_session", MODE_PRIVATE)
        val isLogged = sharedPref.getBoolean("isLogged", false)

        if (isLogged) {
            val intent = Intent(this, home2::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_login)

        val emailInput = findViewById<EditText>(R.id.edtUsuario)
        val passwordInput = findViewById<EditText>(R.id.edtContraseña)
        val loginButton = findViewById<Button>(R.id.btnLogin)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        thread {
            try {
                val url = URL("http://10.0.2.2/plataforma_final/login.php") // 10.0.2.2 = localhost en emulador
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json; utf-8")
                conn.doOutput = true

                val json = JSONObject()
                json.put("email", email)
                json.put("password", password)

                val out = OutputStreamWriter(conn.outputStream)
                out.write(json.toString())
                out.flush()

                val response = conn.inputStream.bufferedReader().use { it.readText() }
                val jsonResponse = JSONObject(response)

                runOnUiThread {
                    if (jsonResponse.getBoolean("success")) {
                        val user = jsonResponse.getJSONObject("user")
                        val nombre = user.getString("nombre")
                        val email = user.getString("email")
                        val rol = user.getString("rol")


                        Toast.makeText(this, "Bienvenido, $nombre!", Toast.LENGTH_LONG).show()

                        // Guardar sesión local
                        val sharedPref = getSharedPreferences("user_session", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("nombre", nombre)
                            putString("email", email)
                            putString("rol", rol)
                            putBoolean("isLogged", true)
                            apply()
                        }


                        // Guardar sesión y pasar a la siguiente actividad
                        val intent = Intent(this, home2::class.java)
                        intent.putExtra("nombre", nombre)
                        intent.putExtra("email", email)
                        intent.putExtra("rol", rol)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, jsonResponse.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
