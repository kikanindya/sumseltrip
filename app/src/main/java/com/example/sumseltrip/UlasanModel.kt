package com.example.sumseltrip

data class UlasanModel(
    val inisial: String,
    val nama: String,
    val waktu: String,
    val rating: Float = 5.0f,
    val isi: String,
    val photos: List<Int> = emptyList(),
    var likeCount: Int = 18,
    var isLiked: Boolean = false
)
