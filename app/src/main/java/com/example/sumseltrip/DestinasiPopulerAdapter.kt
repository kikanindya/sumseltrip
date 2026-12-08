package com.example.sumseltrip

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.graphics.toColorInt
import androidx.recyclerview.widget.RecyclerView

class DestinasiPopulerAdapter(
    private var listDestinasi: List<DestinasiModel>,
    private var favoriteIds: Set<String> = emptySet(),
    private val onItemClick: (DestinasiModel) -> Unit,
    private val onFavoriteClick: (DestinasiModel, Int) -> Unit
) : RecyclerView.Adapter<DestinasiPopulerAdapter.PopulerViewHolder>() {

    class PopulerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgWisata: ImageView = view.findViewById(R.id.imgWisataPopuler)
        val tvKategoriBadge: TextView = view.findViewById(R.id.tvKategoriBadge)
        val btnFavorite: View = view.findViewById(R.id.btnFavoritePopuler)
        val ivFavoriteIcon: ImageView = view.findViewById(R.id.ivFavoriteIconPopuler)
        val tvLokasi: TextView = view.findViewById(R.id.tvLokasiWisataPopuler)
        val tvRating: TextView = view.findViewById(R.id.tvRatingPopuler)
        val tvNama: TextView = view.findViewById(R.id.tvNamaWisataPopuler)
        val tvHarga: TextView = view.findViewById(R.id.tvHargaPopuler)
        val btnDetail: View = view.findViewById(R.id.btnDetailPopuler)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopulerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destinasi_populer, parent, false)
        return PopulerViewHolder(view)
    }

    override fun onBindViewHolder(holder: PopulerViewHolder, position: Int) {
        val item = listDestinasi[position]
        val context = holder.itemView.context

        holder.tvNama.text = item.nama
        holder.tvLokasi.text = item.lokasi.replace("📍 ", "").uppercase()
        holder.tvRating.text = item.rating
        holder.tvHarga.text = item.harga
        holder.imgWisata.setImageResource(item.imageResId)
        holder.tvKategoriBadge.text = item.kategori

        // Status Favorit (Cek dari Firestore favoriteIds jika ada, atau SharedPreferences)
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

        val clickAction = View.OnClickListener { onItemClick(item) }
        holder.itemView.setOnClickListener(clickAction)
        holder.btnDetail.setOnClickListener(clickAction)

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
