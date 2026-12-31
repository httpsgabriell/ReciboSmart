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
    private lateinit var recibosLocal: RecibosLocal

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

        recibosLocal = RecibosLocal(this)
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

                    val lista = response.body() ?: emptyList()

                    apresentarRecibos(lista)

                    // Guarda uma cópia local em segundo plano
                    Thread {
                        recibosLocal.guardar(lista)
                    }.start()

                } else {
                    carregarRecibosLocais()
                }
            }

            override fun onFailure(
                call: Call<List<Recibo>>,
                t: Throwable
            ) {
                carregarRecibosLocais()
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

    // Apresenta a lista e calcula o total de despesas
    private fun apresentarRecibos(
        lista: List<Recibo>,
        offline: Boolean = false
    ) {
        listaCompleta = lista
        filtrarRecibos(pesquisa.query.toString())

        val total = listaCompleta.sumOf { it.valorTotal }

        val tvTotal = findViewById<TextView>(R.id.tvTotalDespesas)

        val titulo = if (offline) {
            "Total guardado"
        } else {
            "Total de despesas"
        }

        tvTotal.text = String.format(
            Locale.forLanguageTag("pt-PT"),
            "$titulo: %.2f €",
            total
        )
    }

    // Recupera os recibos locais quando a API falha
    private fun carregarRecibosLocais() {
        Thread {
            val lista = recibosLocal.carregar()

            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    if (lista != null) {
                        apresentarRecibos(lista, true)

                        Toast.makeText(
                            this,
                            "API indisponível. A mostrar recibos guardados.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            this,
                            "Não existem recibos guardados localmente.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }.start()
    }
}