package com.synergy.fintech.domain.model

data class Payment(
    val id: String,
    val userId: String,
    val amount: Double,
    val purpose: String,
    val method: PaymentMethod,
    val status: PaymentStatus,
    val receiptUrl: String?,
    val createdAt: Long
)

enum class PaymentMethod { BANK_CARD, SBP, MIR_PAY, ACCOUNT }
enum class PaymentStatus { CREATED, PROCESSING, SUCCESS, FAILED, CANCELLED }

data class UserBalance(
    val userId: String,
    val currentBalance: Double,
    val overdueAmount: Double,
    val nextPaymentDate: String
)