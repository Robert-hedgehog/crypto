package com.example.crypto

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel : ViewModel() {

    private val apiClient = CryptoApiClient()

    private val _currentRate = MutableLiveData<String>()
    val currentRate: LiveData<String> = _currentRate

    private val _history = MutableLiveData<List<String>>(emptyList())
    val history: LiveData<List<String>> = _history

    private var timerJob: Job? = null

    fun fetchRate(crypto: String, fiat: String) {
        viewModelScope.launch {
            try {
                val price = apiClient.getRate(crypto, fiat)
                val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                val formatted = "1 $crypto = $price $fiat"

                _currentRate.value = formatted

                val updatedList = _history.value.orEmpty().toMutableList()
                updatedList.add(0, "[$time] $formatted")
                _history.value = updatedList
            } catch (e: Exception) {
                _currentRate.value = "Ошибка загрузки: ${e.message}"
            }
        }
    }

    fun startTimer(intervalSeconds: Long, getPair: () -> Pair<String, String>) {
        stopTimer()
        val delayMs = (intervalSeconds.coerceAtLeast(1)) * 1000L
        timerJob = viewModelScope.launch {
            while (isActive) {
                val (crypto, fiat) = getPair()
                fetchRate(crypto, fiat)
                delay(delayMs)
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}