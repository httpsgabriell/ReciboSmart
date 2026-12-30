package com.example.recibosmart

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.recibosmart.model.Recibo
import java.util.Locale

class ReciboAdapter(
    private val listaRecibos: List<Recibo>,
    private val onReciboClick: (Recibo) -> Unit = {}
) :
    RecyclerView.Adapter<ReciboAdapter.ReciboViewHolder>() {

    class ReciboViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgItemRecibo: ImageView = view.findViewById(R.id.imgItemRecibo)
        val tvLoja: TextView = view.findViewById(R.id.tvLoja)
        val tvData: TextView = view.findViewById(R.id.tvData)
        val tvValor: TextView = view.findViewById(R.id.tvValor)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReciboViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_recibo, parent, false)
        return ReciboViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReciboViewHolder, position: Int) {
        val recibo = listaRecibos[position]

        // Deteta quando o utilizador seleciona um recibo
        holder.itemView.setOnClickListener {
            onReciboClick(recibo)
        }

        holder.tvLoja.text = recibo.loja
        holder.tvValor.text = String.format(Locale.getDefault(), "%.2f €", recibo.valorTotal)
        // Mostra apenas a data (YYYY-MM-DD) sem as horas
        holder.tvData.text = recibo.dataCompra.take(10)

        // Converte o Base64 de volta para imagem (com proteção caso o texto seja inválido)
        try {
            val bytes = Base64.decode(recibo.imagemBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            if (bitmap != null) {
                holder.imgItemRecibo.setImageBitmap(bitmap)
            } else {
                holder.imgItemRecibo.setImageResource(android.R.drawable.ic_menu_gallery)
            }
        } catch (e: Exception) {
            holder.imgItemRecibo.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    override fun getItemCount(): Int = listaRecibos.size
}