package com.example.islamicapp.ui.dualar

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.islamicapp.data.DuaPreferences
import com.example.islamicapp.data.remote.dto.DuaDto
import com.example.islamicapp.data.repository.DuaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DuaUIModel(
    val id: Int,
    val kategori: String,
    val baslik: String,
    val arapca: String,
    val okunus: String,
    val meal: String,
    val gorsel: String,
    val isFavorite: Boolean
)

// Keep for backward compat in search filter
val DuaUIModel.duaMetni: String get() = meal

data class DuaKategoriModel(
    val kategoriAdi: String,
    val gorsel: String,
    val duaSayisi: Int
)

sealed class DualarState {
    object Loading : DualarState()
    data class Success(
        val kategoriler: List<DuaKategoriModel>,
        val tumDualar: List<DuaUIModel>
    ) : DualarState()
    data class Error(val message: String) : DualarState()
}

@HiltViewModel
class DualarViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: DuaRepository
) : ViewModel() {

    private val duaPreferences = DuaPreferences(context)

    private val _apiData = MutableStateFlow<List<DuaDto>?>(null)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DualarState> = combine(
        _apiData,
        _error,
        duaPreferences.favoriteDualarFlow
    ) { apiData, error, favorites ->
        when {
            error != null -> DualarState.Error(error)
            apiData == null -> DualarState.Loading
            else -> {
                val uiModels = apiData.map { dto ->
                    DuaUIModel(
                        id = dto.id,
                        kategori = dto.kategori,
                        baslik = dto.baslik,
                        arapca = dto.arapca,
                        okunus = dto.okunus,
                        meal = dto.meal,
                        gorsel = dto.gorsel,
                        isFavorite = favorites.contains(dto.baslik)
                    )
                }
                val kategoriler = uiModels
                    .groupBy { it.kategori }
                    .map { (kat, dualar) ->
                        DuaKategoriModel(
                            kategoriAdi = kat,
                            gorsel = dualar.first().gorsel,
                            duaSayisi = dualar.size
                        )
                    }
                DualarState.Success(kategoriler = kategoriler, tumDualar = uiModels)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DualarState.Loading)

    init {
        fetchDualar()
    }

    fun fetchDualar() {
        viewModelScope.launch {
            _error.value = null
            _apiData.value = null
            repository.fetchDualar()
                .onSuccess { dualar -> _apiData.value = dualar }
                .onFailure { exception ->
                    _error.value = "Veriler yüklenemedi: ${exception.localizedMessage}"
                }
        }
    }

    fun toggleFavorite(baslik: String) {
        viewModelScope.launch {
            duaPreferences.toggleFavorite(baslik)
        }
    }
}
