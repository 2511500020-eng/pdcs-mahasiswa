package com.a2511500020.mahasiswa.model

import com.google.gson.annotations.SerializedName

data class Jurusan(
    @SerializedName("id")
    val id: String,

    @SerializedName("kode_jurusan")
    val kodeJurusan: String,

    @SerializedName("nama_jurusan")
    val namaJurusan: String,

    @SerializedName("fakultas")
    val fakultas: String
)

data class JurusanResponse(
    val status: Boolean,
    val message: String,
    val data: List<Jurusan>
)