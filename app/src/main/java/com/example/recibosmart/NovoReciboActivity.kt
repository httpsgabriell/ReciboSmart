package com.example.recibosmart

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.recibosmart.model.Recibo
import com.example.recibosmart.retrofit.RetrofitInitializer
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class NovoReciboActivity : AppCompatActivity() {

    private var bitmapAtual: Bitmap? = null

    // Captura uma fotografia através da câmara
    private val tirarFoto = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->

        if (bitmap != null) {
            val imgRecibo: ImageView = findViewById(R.id.imgRecibo)
            imgRecibo.setImageBitmap(bitmap)
            bitmapAtual = bitmap
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_novo_recibo)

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

        val etLoja: EditText = findViewById(R.id.etLoja)
        val etValor: EditText = findViewById(R.id.etValor)
        val btnFotografar: Button = findViewById(R.id.btnFotografar)
        val btnGuardar: Button = findViewById(R.id.btnGuardar)

        btnFotografar.setOnClickListener {
            tirarFoto.launch(null)
        }

        btnGuardar.setOnClickListener {

            val loja = etLoja.text.toString().trim()

            val valorTexto = etValor.text.toString()
                .trim()
                .replace(",", ".")

            val valorTotal = valorTexto.toDoubleOrNull()
            val fotografia = bitmapAtual

            // Validação da fotografia
            if (fotografia == null) {
                Toast.makeText(
                    this,
                    "Tira uma fotografia ao recibo primeiro!",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // Validação do nome da loja
            if (loja.isEmpty()) {
                etLoja.error = "Indica o nome da loja"
                return@setOnClickListener
            }

            // Validação do valor do recibo
            if (
                valorTotal == null ||
                !valorTotal.isFinite() ||
                valorTotal <= 0 ||
                !valorTexto.matches(Regex("""\d+(\.\d{1,2})?"""))
            ) {
                etValor.error =
                    "Indica um valor positivo com até duas casas decimais"

                return@setOnClickListener
            }

            // Impede o envio repetido do mesmo recibo
            definirBotoesAtivos(false)

            Thread {
                try {
                    enviarReciboParaApi(
                        loja,
                        valorTotal,
                        fotografia
                    )
                } catch (e: Exception) {
                    runOnUiThread {
                        definirBotoesAtivos(true)

                        Toast.makeText(
                            this@NovoReciboActivity,
                            "Erro ao preparar o recibo.",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    e.printStackTrace()
                }
            }.start()
        }
    }

    // Ativa ou desativa os botões
    private fun definirBotoesAtivos(ativos: Boolean) {
        findViewById<Button>(R.id.btnGuardar).isEnabled = ativos
        findViewById<Button>(R.id.btnFotografar).isEnabled = ativos
    }

    // Envia o novo recibo para a API
    private fun enviarReciboParaApi(
        loja: String,
        valorTotal: Double,
        fotografia: Bitmap
    ) {

        val fotoBase64 = converterBitmapParaBase64(fotografia)

        val formatoData = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            Locale.US
        )

        formatoData.timeZone = TimeZone.getTimeZone("UTC")

        val dataAtual = formatoData.format(Date())

        val novoRecibo = Recibo(
            loja = loja,
            valorTotal = valorTotal,
            dataCompra = dataAtual,
            imagemBase64 = fotoBase64
        )

        val call = RetrofitInitializer()
            .reciboService()
            .addRecibo(novoRecibo)

        call.enqueue(object : Callback<Recibo> {

            override fun onResponse(
                call: Call<Recibo>,
                response: Response<Recibo>
            ) {

                if (response.isSuccessful) {

                    Toast.makeText(
                        this@NovoReciboActivity,
                        "Sucesso! Recibo guardado na Base de Dados.",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()

                } else {

                    // Permite tentar novamente
                    definirBotoesAtivos(true)

                    Toast.makeText(
                        this@NovoReciboActivity,
                        "Erro do servidor: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<Recibo>,
                t: Throwable
            ) {

                // Reativa os botões caso a API esteja indisponível
                definirBotoesAtivos(true)

                Toast.makeText(
                    this@NovoReciboActivity,
                    "Não foi possível estabelecer ligação à API.",
                    Toast.LENGTH_LONG
                ).show()

                t.printStackTrace()
            }
        })
    }

    // Converte a fotografia para Base64
    private fun converterBitmapParaBase64(bitmap: Bitmap): String {

        val stream = ByteArrayOutputStream()

        bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            70,
            stream
        )

        val byteArray = stream.toByteArray()

        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}