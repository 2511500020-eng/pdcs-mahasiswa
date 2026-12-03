package com.a2511500020.mahasiswa.api

import com.a2511500020.mahasiswa.model.MahasiswaDetailResponse
import com.a2511500020.mahasiswa.model.MahasiswaPostResponse
import com.a2511500020.mahasiswa.model.MahasiswaResponse
import com.a2511500020.mahasiswa.model.JurusanResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.POST
import retrofit2.http.Body


interface ApiInterface {
    @GET("mahasiswa.php")
    suspend fun getDaftarMahasiswa(): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun searchMahasiswa(
        @Query("search") keyword: String
    ): Response<MahasiswaResponse>

    @GET("mahasiswa.php")
    suspend fun getDetailMahasiswa(
        @Query("id") id: String
    ): Response<MahasiswaDetailResponse>
    @POST("mahasiswa.php")
    suspend fun addMahasiswa(
        @Body body: Map<String, String>
    ): Response<MahasiswaPostResponse>

    @GET("jurusan.php")
    suspend fun getDaftarJurusan(): Response<JurusanResponse>
}