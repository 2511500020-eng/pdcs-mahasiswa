
package com.a2511500020.mahasiswa

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.a2511500020.mahasiswa.api.ApiConfig
import com.a2511500020.mahasiswa.databinding.ActivityEditMahasiswaBinding
import com.a2511500020.mahasiswa.model.Jurusan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

class EditMahasiswaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "EXTRA_ID"
        const val EXTRA_NAMA = "EXTRA_NAMA"
        const val EXTRA_NIM = "EXTRA_NIM"
        const val EXTRA_JURUSAN = "EXTRA_JURUSAN"
    }

    private lateinit var binding: ActivityEditMahasiswaBinding

    private var mahasiswaId: String = ""
    private var daftarJurusan: List<Jurusan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityEditMahasiswaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Edit Mahasiswa"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        mahasiswaId = intent.getStringExtra(EXTRA_ID).orEmpty()

        binding.tvIdInfo.text = "ID: $mahasiswaId"
        binding.etNama.setText(intent.getStringExtra(EXTRA_NAMA).orEmpty())
        binding.etNim.setText(intent.getStringExtra(EXTRA_NIM).orEmpty())

        if (mahasiswaId.isEmpty()) {
            Toast.makeText(this, "ID tidak valid", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Ambil daftar jurusan dan pilih jurusan lama
        loadJurusan()

        binding.btnSimpan.setOnClickListener {
            update()
        }
    }

    private fun loadJurusan() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService().getDaftarJurusan()
                }

                if (response.isSuccessful) {
                    daftarJurusan = response.body()?.data.orEmpty()

                    if (daftarJurusan.isNotEmpty()) {

                        val namaJurusan = listOf("Pilih Jurusan") +
                                daftarJurusan.map { it.namaJurusan }

                        val adapter = object : ArrayAdapter<String>(
                            this@EditMahasiswaActivity,
                            R.layout.spinner_jurusan_item,
                            namaJurusan
                        ) {

                            override fun isEnabled(position: Int): Boolean {
                                return position != 0
                            }

                            override fun getView(
                                position: Int,
                                convertView: View?,
                                parent: android.view.ViewGroup
                            ): View {
                                val view = super.getView(
                                    position,
                                    convertView,
                                    parent
                                )

                                view.setBackgroundColor(
                                    android.graphics.Color.TRANSPARENT
                                )

                                return view
                            }

                            override fun getDropDownView(
                                position: Int,
                                convertView: View?,
                                parent: android.view.ViewGroup
                            ): View {
                                val view = super.getDropDownView(
                                    position,
                                    convertView,
                                    parent
                                )

                                view.background =
                                    getDrawable(R.drawable.bg_jurusan_dropdown)

                                view.alpha = if (position == 0) 0.5f else 1f

                                return view
                            }
                        }

                        binding.spinnerJurusan.adapter = adapter

                        // Ambil jurusan_id lama dari Intent
                        val jurusanIdLama = intent
                            .getStringExtra(EXTRA_JURUSAN)
                            .orEmpty()

                        // Cari posisi jurusan berdasarkan ID
                        val posisi = daftarJurusan.indexOfFirst {
                            it.id == jurusanIdLama
                        }

                        // +1 karena posisi 0 adalah placeholder
                        if (posisi >= 0) {
                            binding.spinnerJurusan.setSelection(posisi + 1)
                        }

                    } else {
                        Toast.makeText(
                            this@EditMahasiswaActivity,
                            "Data jurusan kosong",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Gagal memuat jurusan: ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun update() {
        val nama = binding.etNama.text.toString().trim()
        val nim = binding.etNim.text.toString().trim()
        val posisi = binding.spinnerJurusan.selectedItemPosition

        if (nama.isEmpty() || nim.isEmpty() || posisi <= 0) {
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

        // Ambil ID jurusan dari item Spinner yang dipilih
        val jurusanId = daftarJurusan[posisi - 1].id

        binding.btnSimpan.isEnabled = false
        binding.btnSimpan.text = "Mengupdate..."
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val body = mapOf(
                    "nama" to nama,
                    "nim" to nim,
                    "jurusan_id" to jurusanId
                )

                val response = withContext(Dispatchers.IO) {
                    ApiConfig.getApiService()
                        .updateMahasiswa(mahasiswaId, body)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Diupdate",
                        Toast.LENGTH_SHORT
                    ).show()

                    setResult(RESULT_OK)
                    finish()

                } else {
                    val code = response.code()

                    val msg = if (response.body() != null) {
                        response.body()?.message ?: response.message()
                    } else {
                        parseErrorMessage(response)
                    }

                    Toast.makeText(
                        this@EditMahasiswaActivity,
                        "Gagal ($code): $msg",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: SocketTimeoutException) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Timeout — periksa IP & port",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: IOException) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Gagal terhubung (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditMahasiswaActivity,
                    "Terjadi kesalahan (${e.localizedMessage})",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.btnSimpan.isEnabled = true
                binding.btnSimpan.text = "UPDATE"
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val raw = response.errorBody()?.string()

            if (raw.isNullOrEmpty()) return response.message()

            JSONObject(raw).optString("message", response.message())
        } catch (e: Exception) {
            response.message()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
