package com.synergy.fintech.domain.usecase

import com.synergy.fintech.domain.model.Payment
import com.synergy.fintech.domain.repository.PaymentRepository
import com.synergy.fintech.data.security.SessionManager
import javax.inject.Inject

class CreatePaymentUseCase @Inject constructor(
    private val paymentRepo: PaymentRepository,
    private val sessionManager: SessionManager
) {
    suspend operator fun invoke(
        amount: Double,
        purpose: String,
        method: String
    ): Payment {
        // 1. Валидация требований (Анализ требований → Проектирование)
        require(amount > 0) { "Сумма платежа должна быть положительной" }
        require(amount <= 1_000_000) { "Превышен лимит разового платежа (1 000 000 ₽)" }
        require(purpose.isNotBlank() && purpose.length <= 500) { "Некорректное назначение платежа" }
        
        // 2. Проверка сессии и 2FA (Безопасность & Compliance 152-ФЗ)
        require(sessionManager.isSessionValid()) { "Требуется повторная авторизация" }
        
        // 3. Выполнение бизнес-операции
        return paymentRepo.createPayment(amount, purpose, method)
    }
}