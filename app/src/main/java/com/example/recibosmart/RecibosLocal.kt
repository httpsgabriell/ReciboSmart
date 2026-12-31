package com.example.recibosmart

import android.content.Context
import com.example.recibosmart.model.Recibo
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class RecibosLocal(context: Context) {

    private val ficheiro = File(
        context.noBackupFilesDir, "recibos.json"
    )

    private val gson = Gson()

    // Guarda os recibos localmente em formato JSON
    fun guardar(recibos: List<Recibo>): Boolean {
        return try {
            ficheiro.writeText(gson.toJson(recibos))
            true
        } catch (e: Exception) {
            false
        }
    }

    // Recupera os recibos guardados no dispositivo
    fun carregar(): List<Recibo>? {
        return try {
            if (!ficheiro.exists()) {
                return null
            }

            val tipo = object : TypeToken<List<Recibo>>() {}.type

            gson.fromJson(ficheiro.readText(), tipo)
        } catch (e: Exception) {
            null
        }
    }
}