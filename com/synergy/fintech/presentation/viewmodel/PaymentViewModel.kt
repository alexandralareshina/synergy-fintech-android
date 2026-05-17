package com.synergy.fintech.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.synergy.fintech.domain.model.Payment
import com.synergy.fintech.domain.usecase.CreatePaymentUseCase
import com.synergy.fintech.domain.usecase.GetPaymentHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val createPaymentUseCase: CreatePaymentUseCase,
    private val getHistoryUseCase: GetPaymentHistoryUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<PaymentUiState>(PaymentUiState.Idle)
    val state: StateFlow<PaymentUiState> = _state

    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    val payments: StateFlow<List<Payment>> = _payments

    fun createPayment(amount: Double, purpose: String, method: String) = viewModelScope.launch {
        _state.value = PaymentUiState.Loading
        try {
            createPaymentUseCase(amount, purpose, method)
            _state.value = PaymentUiState.Success("Платёж успешно создан")
            loadHistory()
        } catch (e: Exception) {
            _state.value = PaymentUiState.Error(e.message ?: "Ошибка обработки платежа")
        }
    }

    fun loadHistory() = viewModelScope.launch {
        try {
            val userId = sessionManager.getUserId() // внедрить через DI
            _payments.value = getHistoryUseCase(userId)
        } catch (e: Exception) {
            _state.value = PaymentUiState.Error("Не удалось загрузить историю")
        }
    }
}

sealed class PaymentUiState {
    object Idle : PaymentUiState()
    object Loading : PaymentUiState()
    data class Success(val message: String) : PaymentUiState()
    data class Error(val message: String) : PaymentUiState()
}