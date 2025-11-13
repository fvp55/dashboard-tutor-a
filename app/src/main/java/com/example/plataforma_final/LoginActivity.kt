package com.example.plataforma_final

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.plataforma_final.api.LoginRequest
import com.example.plataforma_final.api.LoginResponse
import com.example.plataforma_final.api.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Verificar si ya hay sesión guardada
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
        val request = LoginRequest(email, password)

        val call = RetrofitClient.instance.login(request)
        call.enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                if (response.isSuccessful) {
                    val loginResponse = response.body()
                    if (loginResponse?.success == true && loginResponse.user != null) {
                        val user = loginResponse.user

                        Toast.makeText(this@LoginActivity, "Bienvenido, ${user.nombre}!", Toast.LENGTH_LONG).show()

                        // Guardar sesión local
                        val sharedPref = getSharedPreferences("user_session", MODE_PRIVATE)
                        with(sharedPref.edit()) {
                            putString("nombre", user.nombre)
                            putString("email", user.email)
                            putString("rol", user.rol)
                            putBoolean("isLogged", true)
                            apply()
                        }

                        // Pasar a la siguiente actividad
                        val intent = Intent(this@LoginActivity, home2::class.java)
                        intent.putExtra("nombre", user.nombre)
                        intent.putExtra("email", user.email)
                        intent.putExtra("rol", user.rol)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@LoginActivity, loginResponse?.message ?: "Error de login", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@LoginActivity, "Error en servidor: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                Toast.makeText(this@LoginActivity, "Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}