package com.example.recibosmart

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.recibosmart.model.Recibo
import com.example.recibosmart.retrofit.RetrofitInitializer
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import android.widget.TextView
import java.util.Locale

class ListaRecibosActivity : AppCompatActivity() {

    private lateinit var rvRecibos: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_recibos)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        rvRecibos = findViewById(R.id.rvRecibos)
        rvRecibos.layoutManager = LinearLayoutManager(this)

        carregarRecibos()
    }

    private fun carregarRecibos() {
        val call = RetrofitInitializer().reciboService().getRecibos()

        call.enqueue(object : Callback<List<Recibo>> {
            override fun onResponse(call: Call<List<Recibo>>, response: Response<List<Recibo>>) {
                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    rvRecibos.adapter = ReciboAdapter(lista)
                    // Calcula o valor total de todos os recibos
                    val total = lista.sumOf { it.valorTotal }

                    // Apresenta o total no ecrã
                    val tvTotal = findViewById<TextView>(R.id.tvTotalDespesas)

                    tvTotal.text = String.format(
                        Locale.forLanguageTag("pt-PT"),
                        "Total de despesas: %.2f €",
                        total
                    )
                } else {
                    Toast.makeText(this@ListaRecibosActivity, "Erro ao carregar: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Recibo>>, t: Throwable) {
                Toast.makeText(this@ListaRecibosActivity, "Erro de rede: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}