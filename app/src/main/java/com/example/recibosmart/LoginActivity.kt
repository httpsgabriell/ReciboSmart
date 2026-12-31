package com.example.recibosmart

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        btnEntrar.setOnClickListener {

            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            // Validação do email
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Introduz um email válido"
                return@setOnClickListener
            }

            // Validação da palavra-passe
            if (password.isEmpty()) {
                etPassword.error = "Introduz a palavra-passe"
                return@setOnClickListener
            }

            // TODO: integrar autenticação através da API
            Toast.makeText(
                this,
                "Autenticação ainda indisponível na API.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}