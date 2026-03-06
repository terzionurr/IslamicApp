package com.example.islamicapp.ui.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.islamicapp.data.remote.dto.JuzDetailResponse
import com.example.islamicapp.data.remote.dto.QuranSurahDto
import com.example.islamicapp.data.remote.dto.SurahDetailResponse
import com.example.islamicapp.data.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AyahUiModel(
    val verseNumber: Int,
    val arabicText: String,
    val turkishText: String,
    val surahName: String
)

@HiltViewModel
class QuranViewModel @Inject constructor(
    private val repository: QuranRepository
) : ViewModel() {

    private val _surahs = MutableStateFlow<List<QuranSurahDto>>(emptyList())
    val surahs: StateFlow<List<QuranSurahDto>> = _surahs.asStateFlow()

    private val _surahDetail = MutableStateFlow<SurahDetailResponse?>(null)
    val surahDetail: StateFlow<SurahDetailResponse?> = _surahDetail.asStateFlow()

    private val _juzAyahs = MutableStateFlow<List<AyahUiModel>>(emptyList())
    val juzAyahs: StateFlow<List<AyahUiModel>> = _juzAyahs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        fetchAllSurahs()
    }

    private fun fetchAllSurahs() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            runCatching { repository.getAllSurahs() }
                .onSuccess { response ->
                    if (response.code == 200) {
                        _surahs.value = response.data
                    } else {
                        _errorMessage.value = "Sureler yüklenemedi: ${response.status}"
                    }
                }
                .onFailure {
                    _errorMessage.value = "Hata: ${it.localizedMessage}"
                }
            _isLoading.value = false
        }
    }

    fun fetchSurahDetails(surahNumber: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _surahDetail.value = null // Clear previous
            runCatching { repository.getSurahDetails(surahNumber) }
                .onSuccess { response ->
                    if (response.code == 200) {
                        _surahDetail.value = response
                    } else {
                        _errorMessage.value = "Sure detayları yüklenemedi: ${response.status}"
                    }
                }
                .onFailure {
                    _errorMessage.value = "Hata: ${it.localizedMessage}"
                }
            _isLoading.value = false
        }
    }

    fun fetchJuzDetails(juzNumber: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _juzAyahs.value = emptyList()

            try {
                val arabicDeferred = async { repository.getJuzArabic(juzNumber) }
                val turkishDeferred = async { repository.getJuzTurkish(juzNumber) }

                val arabicResponse = arabicDeferred.await()
                val turkishResponse = turkishDeferred.await()

                if (arabicResponse.code == 200 && turkishResponse.code == 200) {
                    val arabicAyahs = arabicResponse.data.ayahs
                    val turkishAyahs = turkishResponse.data.ayahs

                    val combined = arabicAyahs.mapIndexed { index, arabicAyah ->
                        val turkishAyah = turkishAyahs.getOrNull(index)
                        AyahUiModel(
                            verseNumber = arabicAyah.numberInSurah,
                            arabicText = arabicAyah.text,
                            turkishText = turkishAyah?.text ?: "Çeviri bulunamadı.",
                            surahName = arabicAyah.surah.name
                        )
                    }
                    _juzAyahs.value = combined
                } else {
                    _errorMessage.value = "Cüz detayları yüklenemedi."
                }
            } catch (e: Exception) {
                _errorMessage.value = "Hata: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
