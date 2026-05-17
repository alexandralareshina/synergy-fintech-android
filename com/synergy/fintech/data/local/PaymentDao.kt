package com.synergy.fintech.data.local

import androidx.room.*
import com.synergy.fintech.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: PaymentEntity)

    @Query("SELECT * FROM payments WHERE userId = :uid ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getHistory(uid: String, limit: Int, offset: Int): List<PaymentEntity>

    @Query("SELECT * FROM payments WHERE userId = :uid ORDER BY createdAt DESC")
    fun getHistoryFlow(uid: String): Flow<List<PaymentEntity>>

    @Query("UPDATE payments SET status = 'CANCELLED' WHERE id = :id")
    suspend fun markAsCancelled(id: String)
}