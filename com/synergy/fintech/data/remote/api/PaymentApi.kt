package com.synergy.fintech.data.remote.api

import com.synergy.fintech.data.remote.dto.PaymentDto
import com.synergy.fintech.data.remote.dto.ReceiptDto
import retrofit2.http.*

interface PaymentApi {
    @POST("api/v1/payments")
    suspend fun createPayment(
        @Header("Authorization") token: String,
        @Body request: CreatePaymentDto
    ): PaymentDto

    @GET("api/v1/users/{userId}/payments")
    suspend fun getHistory(
        @Header("Authorization") token: String,
        @Path("userId") userId: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): List<PaymentDto>

    @GET("api/v1/payments/{id}/receipt")
    suspend fun getReceipt(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): ReceiptDto
}

data class CreatePaymentDto(val amount: Double, val purpose: String, val method: String)