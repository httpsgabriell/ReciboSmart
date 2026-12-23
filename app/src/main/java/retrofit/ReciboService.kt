package com.example.recibosmart.retrofit

import com.example.recibosmart.model.Recibo
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ReciboService {
    // Equivalente ao botão GET azul do teu Swagger
    @GET("api/Recibos")
    fun getRecibos(): Call<List<Recibo>>

    // Equivalente ao botão POST verde do teu Swagger
    @POST("api/Recibos")
    fun addRecibo(@Body recibo: Recibo): Call<Recibo>
}