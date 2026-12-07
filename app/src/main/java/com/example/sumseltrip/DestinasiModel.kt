package com.example.sumseltrip

data class DestinasiModel(
    val id: String,
    val nama: String,
    val lokasi: String,
    val rating: String,
    val kategori: String,
    val imageResId: Int,
    val badge: String? = null,
    val harga: String = "Gratis"
)
