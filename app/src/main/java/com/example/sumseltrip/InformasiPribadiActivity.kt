package com.example.sumseltrip

import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class InformasiPribadiActivity : AppCompatActivity() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private var selectedImageUri: Uri? = null
    private var currentPhotoUrl: String = ""

    // Image Picker Launcher dari Galeri Perangkat
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            val ivAvatar = findViewById<ImageView>(R.id.ivAvatar)
            ivAvatar?.setImageURI(uri)
            ivAvatar?.imageTintList = null // Hapus tint default agar foto galeri tampil berwarna
            Toast.makeText(this, "Foto profil dipilih", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_informasi_pribadi)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etNamaLengkap = findViewById<EditText>(R.id.etNamaLengkap)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNomorTelepon = findViewById<EditText>(R.id.etNomorTelepon)
        val tvJenisKelamin = findViewById<TextView>(R.id.tvJenisKelamin)
        val etTanggalLahir = findViewById<EditText>(R.id.etTanggalLahir)
        val etAlamat = findViewById<EditText>(R.id.etAlamat)

        val btnEditFoto = findViewById<View>(R.id.btnEditFoto)
        val btnSimpanPerubahan = findViewById<AppCompatButton>(R.id.btnSimpanPerubahan)
        val btnBatal = findViewById<AppCompatButton>(R.id.btnBatal)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvHapusAkun = findViewById<TextView>(R.id.tvHapusAkun)

        // Buka Image Picker saat ikon pensil diklik
        btnEditFoto?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Pilihan Dialog Jenis Kelamin
        tvJenisKelamin?.setOnClickListener {
            val opsiGender = arrayOf("Laki-laki", "Perempuan")
            AlertDialog.Builder(this)
                .setTitle("Pilih Jenis Kelamin")
                .setItems(opsiGender) { _, which ->
                    tvJenisKelamin.text = opsiGender[which]
                }
                .show()
        }

        // Simpan Perubahan ke Firestore
        btnSimpanPerubahan?.setOnClickListener {
            val namaBaru = etNamaLengkap?.text.toString().trim()
            val emailBaru = etEmail?.text.toString().trim()
            val teleponBaru = etNomorTelepon?.text.toString().trim()
            val jenisKelaminBaru = tvJenisKelamin?.text.toString().trim()
            val tanggalLahirBaru = etTanggalLahir?.text.toString().trim()
            val alamatBaru = etAlamat?.text.toString().trim()

            if (namaBaru.isEmpty()) {
                etNamaLengkap?.error = "Nama lengkap wajib diisi"
                etNamaLengkap?.requestFocus()
                return@setOnClickListener
            }

            val uid = authRepository.getCurrentUserUid()
            if (uid != null) {
                // Inisialisasi dan tampilkan dialog loading
                val loadingDialog = AlertDialog.Builder(this)
                    .setTitle("Proses Menyimpan")
                    .setMessage("Mohon tunggu sebentar, data profil Anda sedang diperbarui...")
                    .setCancelable(false)
                    .create()

                btnSimpanPerubahan.isEnabled = false
                loadingDialog.show()

                lifecycleScope.launch {
                    try {
                        // 1. Salin foto ke memori internal aplikasi di Dispatchers.IO
                        var photoUrlSimpan = currentPhotoUrl
                        if (selectedImageUri != null) {
                            val savedLocalPath = saveImageToInternalStorage(selectedImageUri!!)
                            if (savedLocalPath != null) {
                                photoUrlSimpan = savedLocalPath
                            } else {
                                Toast.makeText(this@InformasiPribadiActivity, "Gagal menyalin gambar foto profil.", Toast.LENGTH_SHORT).show()
                            }
                        }

                        // 2. Simpan/Update data ke Firestore (SetOptions.merge)
                        val updateResult = userRepository.updateUserProfile(
                            uid = uid,
                            nama = namaBaru,
                            email = emailBaru,
                            noHp = teleponBaru,
                            jenisKelamin = jenisKelaminBaru,
                            tanggalLahir = tanggalLahirBaru,
                            alamat = alamatBaru,
                            photoUrl = photoUrlSimpan
                        )

                        // Tutup dialog loading secara aman
                        if (!isFinishing && !isDestroyed && loadingDialog.isShowing) {
                            loadingDialog.dismiss()
                        }
                        btnSimpanPerubahan.isEnabled = true

                        if (updateResult.isSuccess) {
                            AlertDialog.Builder(this@InformasiPribadiActivity)
                                .setTitle("Berhasil 🎉")
                                .setMessage("Informasi pribadi Anda berhasil diperbarui!")
                                .setCancelable(false)
                                .setPositiveButton("OK") { _, _ ->
                                    finish()
                                }
                                .show()
                        } else {
                            val exception = updateResult.exceptionOrNull()
                            val pesanError = exception?.localizedMessage ?: "Gagal memperbarui data ke Firestore."
                            Log.e("InformasiPribadi", "Gagal menyimpan profil ke Firestore", exception)
                            Toast.makeText(this@InformasiPribadiActivity, "Gagal menyimpan: $pesanError", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        if (!isFinishing && !isDestroyed && loadingDialog.isShowing) {
                            loadingDialog.dismiss()
                        }
                        btnSimpanPerubahan.isEnabled = true
                        Log.e("InformasiPribadi", "Exception saat menyimpan profil", e)
                        Toast.makeText(this@InformasiPribadiActivity, "Terjadi kesalahan: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                    } finally {
                        if (!isFinishing && !isDestroyed && loadingDialog.isShowing) {
                            loadingDialog.dismiss()
                        }
                        btnSimpanPerubahan.isEnabled = true
                    }
                }
            } else {
                Toast.makeText(this, "Pengguna tidak terautentikasi.", Toast.LENGTH_SHORT).show()
            }
        }

        btnBack?.setOnClickListener { finish() }
        btnBatal?.setOnClickListener { finish() }
        tvHapusAkun?.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        muatDataProfilLive()
    }

    private fun muatDataProfilLive() {
        val etNamaLengkap = findViewById<EditText>(R.id.etNamaLengkap)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNomorTelepon = findViewById<EditText>(R.id.etNomorTelepon)
        val tvJenisKelamin = findViewById<TextView>(R.id.tvJenisKelamin)
        val etTanggalLahir = findViewById<EditText>(R.id.etTanggalLahir)
        val etAlamat = findViewById<EditText>(R.id.etAlamat)
        val ivAvatar = findViewById<ImageView>(R.id.ivAvatar)

        val uid = authRepository.getCurrentUserUid()
        if (uid != null) {
            lifecycleScope.launch {
                val result = userRepository.getUserProfile(uid)
                if (result.isSuccess) {
                    val profile = result.getOrNull()
                    if (profile != null) {
                        etNamaLengkap?.setText(profile.nama)
                        etEmail?.setText(profile.email)
                        etNomorTelepon?.setText(profile.noHp)
                        if (profile.jenisKelamin.isNotEmpty()) tvJenisKelamin?.text = profile.jenisKelamin
                        if (profile.tanggalLahir.isNotEmpty()) etTanggalLahir?.setText(profile.tanggalLahir)
                        if (profile.alamat.isNotEmpty()) etAlamat?.setText(profile.alamat)

                        if (profile.photoUrl.isNotEmpty()) {
                            currentPhotoUrl = profile.photoUrl
                            try {
                                ivAvatar?.setImageURI(Uri.parse(profile.photoUrl))
                                ivAvatar?.imageTintList = null
                            } catch (e: Exception) {
                                Log.e("InformasiPribadi", "Gagal memuat foto dari URI: ${profile.photoUrl}", e)
                            }
                        }
                    }
                }
            }
        }
    }

    // Fungsi menyimpan file foto dari Uri galeri ke folder penyimpanan internal aplikasi (context.filesDir) di Dispatchers.IO
    private suspend fun saveImageToInternalStorage(uri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = contentResolver.openInputStream(uri) ?: return@withContext null
                val profileDir = File(filesDir, "profile_pictures")
                if (!profileDir.exists()) {
                    profileDir.mkdirs()
                }
                val uid = authRepository.getCurrentUserUid() ?: "user"
                val imageFile = File(profileDir, "profile_${uid}.jpg")
                val outputStream = FileOutputStream(imageFile)

                inputStream.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                Uri.fromFile(imageFile).toString()
            } catch (e: Exception) {
                Log.e("InformasiPribadi", "Error menyimpan foto ke internal storage", e)
                null
            }
        }
    }
}
