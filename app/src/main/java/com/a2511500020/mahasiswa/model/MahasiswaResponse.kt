package com.a2511500020.mahasiswa.model

import com.google.gson.annotations.SerializedName

data class MahasiswaResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: List<Mahasiswa>
)

data class Mahasiswa(
    @SerializedName("id")
    val id: String,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("nama")
    val nama: String,

    @SerializedName("jurusan_id")
    val jurusan_id: String,

    @SerializedName("jurusan")
    val jurusan: String
)

// Untuk GET by ID: data = object tunggal, bukan list
data class MahasiswaDetailResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: Mahasiswa? = null
)

// Untuk POST: data = {"id": ...}, bukan list
data class MahasiswaPostResponse(
    @SerializedName("status")
    val status: Boolean,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("data")
    val data: PostId? = null
)

data class PostId(
    @SerializedName("id")
    val id: String? = null
)
