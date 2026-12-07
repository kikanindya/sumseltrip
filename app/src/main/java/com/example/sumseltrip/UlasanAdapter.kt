package com.example.sumseltrip

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class UlasanAdapter(
    private val listUlasan: List<UlasanModel>
) : RecyclerView.Adapter<UlasanAdapter.UlasanViewHolder>() {

    class UlasanViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvInisialAvatar: TextView = itemView.findViewById(R.id.tvInisialAvatar)
        val tvNamaUser: TextView = itemView.findViewById(R.id.tvNamaUser)
        val tvBintang: TextView = itemView.findViewById(R.id.tvBintang)
        val tvWaktu: TextView = itemView.findViewById(R.id.tvWaktu)
        val tvIsiUlasan: TextView = itemView.findViewById(R.id.tvIsiUlasan)
        val layoutFotoUlasan: View = itemView.findViewById(R.id.layoutFotoUlasan)
        val cardFotoA: CardView = itemView.findViewById(R.id.cardFotoA)
        val imgFotoA: ImageView = itemView.findViewById(R.id.imgFotoA)
        val cardFotoB: CardView = itemView.findViewById(R.id.cardFotoB)
        val imgFotoB: ImageView = itemView.findViewById(R.id.imgFotoB)
        val tvLikeCount: TextView = itemView.findViewById(R.id.tvLikeCount)
        val btnBalas: TextView = itemView.findViewById(R.id.btnBalas)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UlasanViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_ulasan, parent, false)
        return UlasanViewHolder(view)
    }

    override fun onBindViewHolder(holder: UlasanViewHolder, position: Int) {
        val item = listUlasan[position]

        holder.tvInisialAvatar.text = item.inisial
        holder.tvNamaUser.text = item.nama
        holder.tvWaktu.text = item.waktu
        holder.tvIsiUlasan.text = item.isi

        // Star rating formatting
        val stars = when (item.rating.toInt()) {
            5 -> "★★★★★"
            4 -> "★★★★☆"
            3 -> "★★★☆☆"
            2 -> "★★☆☆☆"
            else -> "★☆☆☆☆"
        }
        holder.tvBintang.text = stars

        // Photos handling
        when {
            item.photos.isEmpty() -> {
                holder.layoutFotoUlasan.visibility = View.GONE
            }
            item.photos.size == 1 -> {
                holder.layoutFotoUlasan.visibility = View.VISIBLE
                holder.cardFotoA.visibility = View.VISIBLE
                holder.imgFotoA.setImageResource(item.photos[0])
                holder.cardFotoB.visibility = View.GONE
            }
            else -> {
                holder.layoutFotoUlasan.visibility = View.VISIBLE
                holder.cardFotoA.visibility = View.VISIBLE
                holder.imgFotoA.setImageResource(item.photos[0])
                holder.cardFotoB.visibility = View.VISIBLE
                holder.imgFotoB.setImageResource(item.photos[1])
            }
        }

        // Like button toggle
        fun updateLikeState() {
            holder.tvLikeCount.text = "👍 ${item.likeCount}"
        }
        updateLikeState()

        holder.tvLikeCount.setOnClickListener {
            if (item.isLiked) {
                item.isLiked = false
                item.likeCount--
            } else {
                item.isLiked = true
                item.likeCount++
            }
            updateLikeState()
        }

        // Balas button
        holder.btnBalas.setOnClickListener { view ->
            Toast.makeText(view.context, "Fitur Balas ulasan ${item.nama}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount(): Int = listUlasan.size
}
