package com.example.features.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.model.TripHistoryItem
import com.example.core.model.WalletModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WalletUiState(
    val wallet: WalletModel = WalletModel(),
    val cashTrips: List<TripHistoryItem> = emptyList(),
    val amountInput: String = "100",
    val method: String = "wallet", // wallet | card
    val isLoading: Boolean = false,
    val isRecharging: Boolean = false,
    val statusMessage: String? = null
)

class WalletViewModel(private val repo: Za2zo2aRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.walletFlow.collect { w ->
                _uiState.update { it.copy(wallet = w) }
            }
        }
        viewModelScope.launch {
            repo.historyFlow.collect { trips ->
                _uiState.update { it.copy(cashTrips = trips) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repo.loadWallet()
            repo.getTripHistory()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun setAmount(value: String) {
        _uiState.update { it.copy(amountInput = value, statusMessage = null) }
    }

    fun setMethod(method: String) {
        _uiState.update { it.copy(method = method) }
    }

    fun recharge(onPaymobUrl: (String) -> Unit) {
        val amount = _uiState.value.amountInput.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(statusMessage = "Enter a valid amount") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRecharging = true, statusMessage = null) }
            runCatching { repo.rechargeWallet(amount, _uiState.value.method) }
                .onSuccess { (payUrl, _) ->
                    _uiState.update {
                        it.copy(
                            isRecharging = false,
                            statusMessage = if (payUrl == null) "Added ${amount.toInt()} MAD to wallet" else null
                        )
                    }
                    if (!payUrl.isNullOrBlank()) {
                        onPaymobUrl(payUrl)
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isRecharging = false,
                            statusMessage = err.message ?: "Unable to recharge wallet"
                        )
                    }
                }
        }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    class Factory(private val repo: Za2zo2aRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = WalletViewModel(repo) as T
    }
}
