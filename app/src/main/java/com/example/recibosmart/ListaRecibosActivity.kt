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
import android.widget.EditText

class ListaRecibosActivity : AppCompatActivity() {

    private lateinit var rvRecibos: RecyclerView
    private lateinit var pesquisa: SearchView
    private lateinit var recibosLocal: RecibosLocal
    private var listaOffline = false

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
            val bytes = Base64.decode(
                recibo.imagemBase64,
                Base64.DEFAULT
            )

            val bitmap = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size
            )

            if (bitmap != null) {
                imagem.setImageBitmap(bitmap)
            } else {
                imagem.setImageResource(
                    android.R.drawable.ic_menu_gallery
                )
            }

        } catch (e: Exception) {
            imagem.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Detalhes do recibo")
            .setView(view)
            .setPositiveButton("Fechar", null)

        // Apenas permite editar e eliminar recibos em modo online
        if (!listaOffline && recibo.id > 0) {

            dialog.setNeutralButton("Editar") { _, _ ->
                editarRecibo(recibo)
            }

            dialog.setNegativeButton("Eliminar") { _, _ ->
                confirmarEliminacao(recibo)
            }
        }

        dialog.show()
    }

    // Apresenta a lista e calcula o total de despesas
    private fun apresentarRecibos(
        lista: List<Recibo>,
        offline: Boolean = false
    ) {
        listaOffline = offline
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
            "%s: %.2f €",
            titulo,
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

    // Abre o formulário de edição do recibo
    private fun editarRecibo(recibo: Recibo) {

        val view = layoutInflater.inflate(
            R.layout.dialog_editar_recibo, null
        )

        val etLoja = view.findViewById<EditText>(R.id.etEditarLoja)
        val etValor = view.findViewById<EditText>(R.id.etEditarValor)

        // Preenche os campos com os dados atuais
        etLoja.setText(recibo.loja)
        etValor.setText(recibo.valorTotal.toString())

        val dialog = AlertDialog.Builder(this)
            .setTitle("Editar recibo")
            .setView(view)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar", null)
            .create()

        dialog.show()

        val btnGuardar = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val btnCancelar = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

        btnGuardar.setOnClickListener {

            val loja = etLoja.text.toString().trim()
            val valorTexto = etValor.text.toString().trim()

            val valor = valorTexto
                .replace(",", ".")
                .toDoubleOrNull()

            // Validação do nome da loja
            if (loja.isEmpty()) {
                etLoja.error = "Indica o nome da loja"
                return@setOnClickListener
            }

            // Validação do valor
            if (
                valor == null ||
                !valor.isFinite() ||
                valor <= 0 ||
                !valorTexto.matches(Regex("""\d+([.,]\d{1,2})?"""))
            ) {
                etValor.error =
                    "Indica um valor positivo com até duas casas decimais"

                return@setOnClickListener
            }

            // Cria uma cópia com os dados atualizados
            val reciboAtualizado = recibo.copy(
                loja = loja,
                valorTotal = valor
            )

            // Impede pedidos repetidos
            btnGuardar.isEnabled = false
            btnCancelar.isEnabled = false
            dialog.setCancelable(false)

            // Envia o pedido PUT para a API
            val call = RetrofitInitializer()
                .reciboService()
                .editarRecibo(recibo.id, reciboAtualizado)

            call.enqueue(object : Callback<Void> {

                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {

                    if (response.isSuccessful) {

                        Toast.makeText(
                            this@ListaRecibosActivity,
                            "Recibo atualizado com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        dialog.dismiss()

                        // Atualiza a lista através da API
                        carregarRecibos()

                    } else {

                        btnGuardar.isEnabled = true
                        btnCancelar.isEnabled = true
                        dialog.setCancelable(true)

                        Toast.makeText(
                            this@ListaRecibosActivity,
                            "Não foi possível editar. Erro: ${response.code()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<Void>,
                    t: Throwable
                ) {

                    btnGuardar.isEnabled = true
                    btnCancelar.isEnabled = true
                    dialog.setCancelable(true)

                    Toast.makeText(
                        this@ListaRecibosActivity,
                        "Não foi possível ligar à API.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
        }
    }

    // Pede confirmação antes de eliminar um recibo
    private fun confirmarEliminacao(recibo: Recibo) {

        AlertDialog.Builder(this)
            .setTitle("Eliminar recibo")
            .setMessage(
                "Tens a certeza de que pretendes eliminar " +
                        "o recibo de ${recibo.loja}?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->

                // TODO: integrar a operação DELETE da API
                Toast.makeText(
                    this,
                    "A eliminação ainda não está disponível na API.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .show()
    }

    // Executa um pedido de alteração à API
    private fun executarAlteracao(
        pedido: Call<Void>,
        mensagemSucesso: String,
        aoConcluir: () -> Unit,
        aoFalhar: () -> Unit = {}
    ) {
        pedido.enqueue(object : Callback<Void> {

            override fun onResponse(
                call: Call<Void>,
                response: Response<Void>
            ) {
                if (isFinishing || isDestroyed) return

                if (response.isSuccessful) {

                    aoConcluir()

                    Toast.makeText(
                        this@ListaRecibosActivity,
                        mensagemSucesso,
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    aoFalhar()

                    val mensagem = when (response.code()) {
                        404, 405 -> "Operação indisponível ou recibo não encontrado."
                        401 -> "É necessário iniciar sessão."
                        403 -> "Não tens permissão para esta operação."
                        else -> "Erro ao realizar a operação."
                    }

                    Toast.makeText(
                        this@ListaRecibosActivity,
                        mensagem,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<Void>,
                t: Throwable
            ) {
                if (isFinishing || isDestroyed) return

                aoFalhar()

                Toast.makeText(
                    this@ListaRecibosActivity,
                    "Não foi possível comunicar com a API.",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }
}