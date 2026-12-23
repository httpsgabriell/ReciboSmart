package com.example.recibosmart.retrofit

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitInitializer {
    private val retrofit = Retrofit.Builder()
        // O endereço que liga o telemóvel virtual à API no teu PC
        .baseUrl("http://127.0.0.1:5059/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    fun reciboService(): ReciboService = retrofit.create(ReciboService::class.java)
}