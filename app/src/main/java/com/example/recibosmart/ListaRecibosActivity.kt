package com.example.recibosmart

import android.os.Bundle
import android.widget.Toast
import android.widget.TextView
import android.widget.SearchView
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
import java.util.Locale
import androidx.appcompat.app.AlertDialog
import android.graphics.BitmapFactory
import android.util.Base64
import android.widget.ImageView

class ListaRecibosActivity : AppCompatActivity() {

    private lateinit var rvRecibos: RecyclerView
    private lateinit var pesquisa: SearchView

    // Guarda a lista original de recibos
    private var listaCompleta: List<Recibo> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_recibos)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        rvRecibos = findViewById(R.id.rvRecibos)
        rvRecibos.layoutManager = LinearLayoutManager(this)

        pesquisa = findViewById(R.id.svPesquisa)

        // Deteta alterações no texto da pesquisa
        pesquisa.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {

                override fun onQueryTextSubmit(query: String?): Boolean {
                    filtrarRecibos(query.orEmpty())
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    filtrarRecibos(newText.orEmpty())
                    return true
                }
            }
        )

        carregarRecibos()
    }

    // Filtra os recibos pelo nome da loja
    private fun filtrarRecibos(texto: String) {
        val listaFiltrada = listaCompleta.filter {
            it.loja.contains(texto, ignoreCase = true)
        }

        rvRecibos.adapter = ReciboAdapter(listaFiltrada) { recibo ->
            mostrarDetalhes(recibo)
        }
    }
    // Obtém os recibos através da API
    private fun carregarRecibos() {

        val call = RetrofitInitializer()
            .reciboService().getRecibos()

        call.enqueue(object : Callback<List<Recibo>> {

            override fun onResponse(
                call: Call<List<Recibo>>,
                response: Response<List<Recibo>>
            ) {
                if (response.isSuccessful) {

                    listaCompleta = response.body() ?: emptyList()

                    filtrarRecibos(pesquisa.query.toString())

                    // Calcula o total de despesas
                    val total = listaCompleta.sumOf {
                        it.valorTotal
                    }

                    val tvTotal = findViewById<TextView>(
                        R.id.tvTotalDespesas
                    )

                    tvTotal.text = String.format(
                        Locale.forLanguageTag("pt-PT"),
                        "Total de despesas: %.2f €",
                        total
                    )

                } else {
                    Toast.makeText(
                        this@ListaRecibosActivity,
                        "Erro ao carregar: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<List<Recibo>>,
                t: Throwable
            ) {
                Toast.makeText(
                    this@ListaRecibosActivity,
                    "Erro de rede: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    // Apresenta os detalhes do recibo selecionado
    private fun mostrarDetalhes(recibo: Recibo) {

        val view = layoutInflater.inflate(
            R.layout.dialog_detalhe_recibo, null
        )

        val imagem = view.findViewById<ImageView>(R.id.imgDetalhe)
        val detalhes = view.findViewById<TextView>(R.id.tvDetalhes)

        val valor = String.format(
            Locale.forLanguageTag("pt-PT"),
            "%.2f",
            recibo.valorTotal
        )

        detalhes.text = "Loja: ${recibo.loja}\n" +
                "Data: ${recibo.dataCompra.take(10)}\n" +
                "Valor: $valor €"

        // Converte Base64 para imagem
        try {
            val bytes = Base64.decode(recibo.imagemBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

            if (bitmap != null) {
                imagem.setImageBitmap(bitmap)
            } else {
                imagem.setImageResource(android.R.drawable.ic_menu_gallery)
            }

        } catch (e: Exception) {
            imagem.setImageResource(android.R.drawable.ic_menu_gallery)
        }

        AlertDialog.Builder(this)
            .setTitle("Detalhes do recibo")
            .setView(view)
            .setPositiveButton("Fechar", null)
            .show()
    }
}