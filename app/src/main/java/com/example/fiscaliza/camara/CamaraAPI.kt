package com.example.fiscaliza.camara

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface CamaraApi {

    @GET("deputados")
    suspend fun listarDeputados(
        @Query("siglaUf") uf: String? = null,
        @Query("ordem") ordem: String = "ASC",
        @Query("ordenarPor") ordenarPor: String = "nome",
    ): Camara.ListaDeputados

    @GET("deputados/{id}")
    suspend fun buscarDeputado(
        @Path("id") id: Int,
    ): Camara.PerfilDeputado

    @GET("deputados/{id}/despesas")
    suspend fun listarDespesas(
        @Path("id") id: Int,
        @Query("ano") ano: Int,
        @Query("itens") itens: Int = 100,
        @Query("ordem") ordem: String = "DESC",
        @Query("ordenarPor") ordenarPor: String = "dataDocumento",
    ): Camara.ListaDespesas
}

object RetrofitClient {
    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: CamaraApi = Retrofit.Builder()
        .client(okHttpClient)
        .baseUrl("https://dadosabertos.camara.leg.br/api/v2/")
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(CamaraApi::class.java)
}