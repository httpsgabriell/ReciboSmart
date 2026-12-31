package com.example.recibosmart

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.Button

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btnVerRecibos: Button = findViewById(R.id.btnVerRecibos)
        btnVerRecibos.setOnClickListener {
            val intent = Intent(this, ListaRecibosActivity::class.java)
            startActivity(intent)
        }

        val btnLogin: Button = findViewById(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
    fun abrirEcraSobre(view: android.view.View) {
        val intent = android.content.Intent(this, SobreActivity::class.java)
        startActivity(intent)
    }
    fun abrirEcraNovoRecibo(view: android.view.View) {
        val intent = android.content.Intent(this, NovoReciboActivity::class.java)
        startActivity(intent)
    }
}