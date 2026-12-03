package com.example.sumseltrip

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChatAdapter(
    private val messagesList: MutableList<ChatMessage>,
    private val onChipClickListener: ((String) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_BOT = 2
    }

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUserMessage: TextView = view.findViewById(R.id.tvUserMessage)
        val tvUserTimestamp: TextView = view.findViewById(R.id.tvUserTimestamp)
    }

    class BotViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBotMessage: TextView = view.findViewById(R.id.tvBotMessage)
        val tvBotTimestamp: TextView = view.findViewById(R.id.tvBotTimestamp)
        val layoutRecCard: LinearLayout = view.findViewById(R.id.layoutRecommendationCard)
        val ivRecImage: ImageView = view.findViewById(R.id.ivRecImage)
        val tvRecTitle: TextView = view.findViewById(R.id.tvRecTitle)
        val tvRecRatingLocation: TextView = view.findViewById(R.id.tvRecRatingLocation)
        val tvRecTags: TextView = view.findViewById(R.id.tvRecTags)
        val layoutActionChips: LinearLayout = view.findViewById(R.id.layoutActionChips)
        val btnActionChip1: Button = view.findViewById(R.id.btnActionChip1)
        val btnActionChip2: Button = view.findViewById(R.id.btnActionChip2)
    }

    override fun getItemViewType(position: Int): Int {
        return if (messagesList[position].isUser) VIEW_TYPE_USER else VIEW_TYPE_BOT
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == VIEW_TYPE_USER) {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_chat_user, parent, false)
            UserViewHolder(view)
        } else {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_chat_bot, parent, false)
            BotViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val chat = messagesList[position]
        if (holder is UserViewHolder) {
            holder.tvUserMessage.text = chat.message
            holder.tvUserTimestamp.text = chat.timestamp
        } else if (holder is BotViewHolder) {
            holder.tvBotMessage.text = chat.message
            holder.tvBotTimestamp.text = chat.timestamp

            // Bind recommendation card if available
            val rec = chat.recommendationCard
            if (rec != null) {
                holder.layoutRecCard.visibility = View.VISIBLE
                holder.tvRecTitle.text = rec.title
                holder.tvRecRatingLocation.text = "${rec.rating} • ${rec.location}"
                holder.tvRecTags.text = rec.tags.joinToString(" • ")
                if (rec.imageResId != 0) {
                    holder.ivRecImage.setImageResource(rec.imageResId)
                }
            } else {
                holder.layoutRecCard.visibility = View.GONE
            }

            // Bind action chips if available
            val chips = chat.actionChips
            if (!chips.isNullOrEmpty()) {
                holder.layoutActionChips.visibility = View.VISIBLE
                if (chips.isNotEmpty()) {
                    holder.btnActionChip1.text = chips[0].label
                    holder.btnActionChip1.visibility = View.VISIBLE
                    holder.btnActionChip1.setOnClickListener {
                        onChipClickListener?.invoke(chips[0].label)
                    }
                } else {
                    holder.btnActionChip1.visibility = View.GONE
                }

                if (chips.size > 1) {
                    holder.btnActionChip2.text = chips[1].label
                    holder.btnActionChip2.visibility = View.VISIBLE
                    holder.btnActionChip2.setOnClickListener {
                        onChipClickListener?.invoke(chips[1].label)
                    }
                } else {
                    holder.btnActionChip2.visibility = View.GONE
                }
            } else {
                holder.layoutActionChips.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = messagesList.size

    fun addMessage(message: ChatMessage) {
        messagesList.add(message)
        notifyItemInserted(messagesList.size - 1)
    }

    fun clearMessages() {
        messagesList.clear()
        notifyDataSetChanged()
    }
}
