package com.synergy.fintech.domain.repository

import com.synergy.fintech.domain.model.Payment
import kotlinx.coroutines.flow.Flow

interface PaymentRepository {
    suspend fun createPayment(amount: Double, purpose: String, method: String): Payment
    suspend fun getPaymentHistory(userId: String, limit: Int = 20, offset: Int = 0): List<Payment>
    suspend fun getReceiptUrl(paymentId: String): String?
    suspend fun cancelPayment(paymentId: String): Boolean
    fun getPaymentHistoryFlow(userId: String): Flow<List<Payment>>
}