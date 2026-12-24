package com.example.dragonitedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.example.dragonitedex.data.local.DragoniteCacheManager
import com.example.dragonitedex.data.remote.DragoniteApiService
import com.example.dragonitedex.data.repository.DragoniteRepository
import com.example.dragonitedex.ui.screens.DragoniteHomeScreen
import com.example.dragonitedex.ui.theme.DragoniteDexTheme
import com.example.dragonitedex.viewmodel.DragoniteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DragoniteDexTheme {
                val cacheManager = remember { DragoniteCacheManager(this) }
                val repository = remember { DragoniteRepository(cacheManager) }
                val viewModel = remember { DragoniteViewModel(repository) }
                val apiService = remember { DragoniteApiService() }
                val uiState by viewModel.uiState.collectAsState()

                DragoniteHomeScreen(
                    uiState = uiState,
                    onSearchChange = viewModel::onSearchChange,
                    onTypeSelected = viewModel::onTypeSelected,
                    onRegionSelected = viewModel::onRegionSelected,
                    onToggleFavoritesOnly = viewModel::toggleFavoritesOnly,
                    onToggleLayout = viewModel::toggleLayoutMode,
                    onRefresh = { viewModel.refreshFromServer { apiService.fetchDragoniteLineFirst() } },
                    onClearFilters = viewModel::clearFilters,
                    onOpenDetail = viewModel::openDetail,
                    onCloseDetail = viewModel::closeDetail,
                    onToggleFavorite = viewModel::toggleFavorite
                )
            }
        }
    }
}