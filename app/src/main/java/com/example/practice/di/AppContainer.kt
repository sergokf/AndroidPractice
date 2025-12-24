package com.example.practice.di

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.practice.data.NetworkMediaRepository
import com.example.practice.data.ProfileDataSource
import com.example.practice.data.local.FavoritesDatabase
import com.example.practice.data.local.FavoritesRepository
import com.example.practice.data.remote.PoiskKinoApi
import com.example.practice.feature.filters.FilterBadgeCache
import com.example.practice.network.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow

object AppContainer {
    private var initialized = false
    private lateinit var appContext: Context

    private val Context.filtersDataStore by preferencesDataStore(name = "filters_prefs")
    private val Context.profileDataStore by preferencesDataStore(name = "profile_prefs")

    val badgeCache: FilterBadgeCache by lazy { FilterBadgeCache(MutableStateFlow(false)) }

    val mediaRepository by lazy { NetworkMediaRepository(ApiClient.api) }

    val favoritesRepository by lazy {
        val db = Room.databaseBuilder(
            appContext,
            FavoritesDatabase::class.java,
            "favorites.db"
        ).fallbackToDestructiveMigration().build()
        FavoritesRepository(db.favoritesDao())
    }

    val filtersDataStore by lazy { appContext.filtersDataStore }
    
    val profileDataSource by lazy { ProfileDataSource(appContext.profileDataStore) }

    fun initialize(context: Context) {
        if (initialized) return
        appContext = context.applicationContext
        initialized = true
    }
}

