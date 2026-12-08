package com.example.sumseltrip

data class DestinasiModel(
    val id: String = "",
    val nama: String = "",
    val lokasi: String = "",
    val rating: String = "★ 4.9",
    val kategori: String = "Wisata Alam",
    val imageResId: Int = R.drawable.img_gunung_dempo,
    val badge: String? = null,
    val harga: String = "Gratis",
    val deskripsi: String = "",
    val jamBuka: String = "24 jam",
    val gambarUrl: String = ""
) {
    fun stableId(): String {
        return if (id.isNotEmpty()) id else nama.lowercase().trim().replace("\\s+".toRegex(), "_")
    }
}
