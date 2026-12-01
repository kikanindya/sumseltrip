package com.example.sumseltrip

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FavoritAdapter(
    private val listDestinasi: List<DestinasiModel>,
    private val onItemClick: (DestinasiModel) -> Unit
) : RecyclerView.Adapter<FavoritAdapter.FavoritViewHolder>() {

    class FavoritViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgWisata: ImageView = view.findViewById(R.id.imgWisataFavorit)
        val tvNama: TextView = view.findViewById(R.id.tvNamaWisataFavorit)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasiWisataFavorit)
        val tvRating: TextView = view.findViewById(R.id.tvRatingFavorit)
        val tvKategori: TextView = view.findViewById(R.id.tvKategoriFavorit)
        val btnDetail: Button = view.findViewById(R.id.btnDetailFavorit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destinasi_favorit, parent, false)
        return FavoritViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoritViewHolder, position: Int) {
        val item = listDestinasi[position]
        holder.tvNama.text = item.nama
        holder.tvLokasi.text = item.lokasi
        holder.tvRating.text = item.rating
        holder.tvKategori.text = item.kategori
        holder.imgWisata.setImageResource(item.imageResId)

        holder.itemView.setOnClickListener { onItemClick(item) }
        holder.btnDetail.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount() = listDestinasi.size
}
