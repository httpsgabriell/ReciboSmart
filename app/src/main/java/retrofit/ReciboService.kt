package com.example.recibosmart.retrofit

import com.example.recibosmart.model.Recibo
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Path

interface ReciboService {

    @GET("api/Recibos")
    fun getRecibos(): Call<List<Recibo>>

    @POST("api/Recibos")
    fun addRecibo(@Body recibo: Recibo): Call<Recibo>

    @PUT("api/Recibos/{id}")
    fun editarRecibo(
        @Path("id") id: Int,
        @Body recibo: Recibo
    ): Call<Void>

    @DELETE("api/Recibos/{id}")
    fun eliminarRecibo(
        @Path("id") id: Int
    ): Call<Void>
}