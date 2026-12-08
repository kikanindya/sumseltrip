package com.example.sumseltrip

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView

class HasilPencarianAdapter(
    private var listDestinasi: List<DestinasiModel>,
    private var favoriteIds: Set<String> = emptySet(),
    private val onItemClick: (DestinasiModel) -> Unit,
    private val onFavoriteClick: (DestinasiModel, Int) -> Unit
) : RecyclerView.Adapter<HasilPencarianAdapter.HasilViewHolder>() {

    class HasilViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgWisata: ImageView = view.findViewById(R.id.imgWisataHasil)
        val tvBadge: TextView = view.findViewById(R.id.tvBadgeHasil)
        val btnFavorite: View = view.findViewById(R.id.btnFavoriteHasil)
        val ivFavoriteIcon: ImageView = view.findViewById(R.id.ivFavoriteIconHasil)
        val tvNama: TextView = view.findViewById(R.id.tvNamaWisataHasil)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasiWisataHasil)
        val tvRating: TextView = view.findViewById(R.id.tvRatingHasil)
        val tvHarga: TextView = view.findViewById(R.id.tvHargaHasil)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HasilViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hasil_pencarian, parent, false)
        return HasilViewHolder(view)
    }

    override fun onBindViewHolder(holder: HasilViewHolder, position: Int) {
        val item = listDestinasi[position]
        val context = holder.itemView.context

        holder.tvNama.text = item.nama
        holder.tvLokasi.text = item.lokasi
        holder.tvRating.text = item.rating
        holder.tvHarga.text = item.harga
        holder.imgWisata.setImageResource(item.imageResId)

        // Badge
        if (!item.badge.isNullOrEmpty()) {
            holder.tvBadge.text = item.badge
            holder.tvBadge.visibility = View.VISIBLE
        } else {
            holder.tvBadge.visibility = View.GONE
        }

        // Warna Harga (Hijau untuk Gratis, Merah/Oranye untuk Berbayar)
        if (item.harga.equals("Gratis", ignoreCase = true)) {
            holder.tvHarga.setTextColor("#10B981".toColorInt())
        } else {
            holder.tvHarga.setTextColor("#EF4444".toColorInt())
        }

        // Status Favorit (Cek dari Firestore favoriteIds jika ada, atau SharedPreferences lokal)
        val isFav = if (favoriteIds.isNotEmpty()) {
            favoriteIds.contains(item.stableId())
        } else {
            FavoritManager.isFavorite(context, item.stableId())
        }

        if (isFav) {
            holder.ivFavoriteIcon.setImageResource(R.drawable.ic_heart_filled)
            holder.ivFavoriteIcon.imageTintList = ColorStateList.valueOf("#EF4444".toColorInt())
        } else {
            holder.ivFavoriteIcon.setImageResource(R.drawable.ic_heart_outline)
            holder.ivFavoriteIcon.imageTintList = ColorStateList.valueOf("#64748B".toColorInt())
        }

        holder.itemView.setOnClickListener { onItemClick(item) }

        holder.btnFavorite.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) {
                onFavoriteClick(item, pos)
            }
        }
    }

    override fun getItemCount(): Int = listDestinasi.size

    fun updateData(newList: List<DestinasiModel>, newFavIds: Set<String> = favoriteIds) {
        listDestinasi = newList
        favoriteIds = newFavIds
        notifyDataSetChanged()
    }

    fun updateFavoriteIds(newFavIds: Set<String>) {
        favoriteIds = newFavIds
        notifyDataSetChanged()
    }
}
