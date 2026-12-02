package com.example.sumseltrip

import android.content.Context
import android.content.SharedPreferences

object FavoritManager {
    private const val PREF_NAME = "favorit_prefs"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isFavorite(context: Context, wisataId: String): Boolean {
        val prefs = getPrefs(context)
        if (!prefs.contains(wisataId)) {
            // Standard initial defaults
            val defaultFavorites = setOf("gunung_dempo", "bukit_serelo", "danau_ranau", "danau_shuji", "pulau_kemaro")
            return defaultFavorites.contains(wisataId)
        }
        return prefs.getBoolean(wisataId, false)
    }

    fun setFavorite(context: Context, wisataId: String, isFav: Boolean) {
        getPrefs(context).edit().putBoolean(wisataId, isFav).apply()
    }

    fun toggleFavorite(context: Context, wisataId: String): Boolean {
        val newState = !isFavorite(context, wisataId)
        setFavorite(context, wisataId, newState)
        return newState
    }
}
