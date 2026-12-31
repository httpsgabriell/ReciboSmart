package com.example.recibosmart.model

data class Recibo(
    val loja: String,
    val valorTotal: Double,
    val dataCompra: String,
    val imagemBase64: String,
    val id: Int = 0
)