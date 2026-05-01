package com.example.inventryman.data.db

import androidx.room.*
import com.example.inventryman.data.model.Bill
import com.example.inventryman.data.model.BillItem
import com.example.inventryman.data.model.BillWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {

    @Transaction
    @Query("SELECT * FROM bills ORDER BY date DESC")
    fun getAllBillsWithItems(): Flow<List<BillWithItems>>

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :billId")
    suspend fun getBillWithItems(billId: Long): BillWithItems?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: Bill): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillItems(items: List<BillItem>)

    @Transaction
    suspend fun insertBillWithItems(bill: Bill, items: List<BillItem>): Long {
        val billId = insertBill(bill)
        insertBillItems(items.map { it.copy(billId = billId) })
        return billId
    }

    @Update
    suspend fun updateBill(bill: Bill)

    @Query("DELETE FROM bill_items WHERE billId = :billId")
    suspend fun deleteBillItems(billId: Long)

    @Transaction
    suspend fun updateBillWithItems(bill: Bill, items: List<BillItem>) {
        updateBill(bill)
        deleteBillItems(bill.id)
        insertBillItems(items.map { it.copy(billId = bill.id) })
    }

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBill(billId: Long)
}
