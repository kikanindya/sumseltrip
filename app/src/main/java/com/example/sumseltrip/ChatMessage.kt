package com.example.sumseltrip

data class RecommendationCard(
    val title: String,
    val rating: String,
    val location: String,
    val tags: List<String>,
    val imageResId: Int,
    val badgeText: String = "Populer & Ikonik",
)

data class ActionChip(
    val label: String,
    val isPrimary: Boolean = false,
    val actionType: String = "",
)

data class ChatMessage(
    val message: String,
    val isUser: Boolean,
    val timestamp: String,
    val recommendationCard: RecommendationCard? = null,
    val actionChips: List<ActionChip>? = null,
)
