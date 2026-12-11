
package com.a2511500020.mahasiswa

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.a2511500020.mahasiswa.api.ApiConfig
import com.a2511500020.mahasiswa.databinding.ActivityTambahMahasiswaBinding
import com.a2511500020.mahasiswa.model.Jurusan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class TambahMahasiswaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahMahasiswaBinding

    private var daftarJurusan: List<Jurusan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTambahMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadJurusan()

        supportActionBar?.title = "Tambah Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnSimpan.setOnClickListener {
            simpan()
        }
    }

    private fun loadJurusan() {
        lifecycleScope.launch {
            try {
                val response = ApiConfig.getApiService().getDaftarJurusan()

                if (response.isSuccessful) {
                    daftarJurusan = response.body()?.data.orEmpty()

                    if (daftarJurusan.isNotEmpty()) {

                        val namaJurusan = listOf("Pilih Jurusan") +
                                daftarJurusan.map { it.namaJurusan }

//                        val adapter = ArrayAdapter(
//                            this@TambahMahasiswaActivity,
//                            android.R.layout.simple_spinner_item,
//                            namaJurusan
//                        )

                        val adapter = object : ArrayAdapter<String>(
                            this@TambahMahasiswaActivity,
                            R.layout.spinner_jurusan_item,
                            namaJurusan
                        ) {

                            // Placeholder tidak bisa dipilih
                            override fun isEnabled(position: Int): Boolean {
                                return position != 0
                            }

                            // Tampilan Spinner saat tertutup
                            override fun getView(
                                position: Int,
                                convertView: View?,
                                parent: android.view.ViewGroup
                            ): View {
                                val view = super.getView(position, convertView, parent)
                                view.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                return view
                            }

                            // Tampilan daftar saat Spinner dibuka
                            override fun getDropDownView(
                                position: Int,
                                convertView: View?,
                                parent: android.view.ViewGroup
                            ): View {
                                val view = super.getDropDownView(position, convertView, parent)

                                view.background = getDrawable(R.drawable.bg_jurusan_dropdown)

                                if (position == 0) {
                                    view.alpha = 0.5f
                                } else {
                                    view.alpha = 1f
                                }

                                return view
                            }
                        }

                        binding.spinnerJurusan.adapter = adapter

                    } else {
                        Toast.makeText(
                            this@TambahMahasiswaActivity,
                            "Data jurusan kosong",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Gagal memuat jurusan: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun simpan() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val posisi = binding.spinnerJurusan.selectedItemPosition

        if (posisi <= 0) {
            Toast.makeText(
                this,
                "Lengkapi nama, NIM, dan Jurusan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val jurusanId = daftarJurusan[posisi - 1].id

        // 1. Validasi client-side (sebelum request)
        if (nama.isEmpty() || nim.isEmpty()) {
            Toast.makeText(
                this,
                "Lengkapi nama, NIM, dan Jurusan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (nim.length < 8) {
            binding.etNim.error = "NIM minimal 8 karakter"
            return
        }

//        if (jurusanId.toIntOrNull() == null) {
//            binding.etJurusanId.error = "Jurusan ID harus angka (cek tabel jurusan)"
//            return
//        }

        // Kunci tombol agar tidak double-click
        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Menyimpan..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().addMahasiswa(body)
                }

                // Kalau sukses
                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Tersimpan",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK) // Pemicu refresh di MainActivity
                    finish()

                } else {
                    // Gagal, kembalikan code dan pesan dari server
                    val code = response.code()

                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }

                    Toast.makeText(
                        this@TambahMahasiswaActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Timeout — periksa IP & port server",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: IOException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: HttpException) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Kesalahan HTTP (${e.code()})",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@TambahMahasiswaActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "SIMPAN"
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val row = response.errorBody()?.string()
            if (row.isNullOrEmpty()) return response.message()
            JSONObject(row).optString("message", response.message())
        } catch (e: Exception) {
            response.message()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
