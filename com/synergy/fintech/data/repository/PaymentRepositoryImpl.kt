package com.synergy.fintech.data.repository

import com.synergy.fintech.data.local.PaymentDao
import com.synergy.fintech.data.remote.api.PaymentApi
import com.synergy.fintech.domain.model.Payment
import com.synergy.fintech.domain.repository.PaymentRepository
import com.synergy.fintech.data.security.SessionManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val api: PaymentApi,
    private val dao: PaymentDao,
    private val sessionManager: SessionManager
) : PaymentRepository {

    override suspend fun createPayment(amount: Double, purpose: String, method: String): Payment {
        val token = sessionManager.getAccessToken() 
            ?: throw IllegalStateException("Отсутствует токен авторизации")
        val dto = api.createPayment("Bearer $token", com.synergy.fintech.data.remote.api.CreatePaymentDto(amount, purpose, method))
        val entity = dto.toEntity()
        dao.insert(entity)
        return entity.toDomain()
    }

    override suspend fun getPaymentHistory(userId: String, limit: Int, offset: Int): List<Payment> {
        val token = sessionManager.getAccessToken() ?: return emptyList()
        val dtos = api.getHistory("Bearer $token", userId, limit, offset)
        dtos.forEach { dao.insert(it.toEntity()) }
        return dtos.map { it.toDomain() }
    }

    override suspend fun getReceiptUrl(paymentId: String): String? {
        val token = sessionManager.getAccessToken() ?: return null
        return try { api.getReceipt("Bearer $token", paymentId).receiptUrl } catch (_: Exception) { null }
    }

    override suspend fun cancelPayment(paymentId: String): Boolean {
        dao.markAsCancelled(paymentId)
        return true // В продакшене здесь вызов API отмены
    }

    override fun getPaymentHistoryFlow(userId: String): Flow<List<Payment>> =
        dao.getHistoryFlow(userId).map { list -> list.map { it.toDomain() } }
}