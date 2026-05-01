package com.example.inventryman.data.repository

import com.example.inventryman.data.db.BillDao
import com.example.inventryman.data.model.Bill
import com.example.inventryman.data.model.BillItem
import com.example.inventryman.data.model.BillWithItems
import kotlinx.coroutines.flow.Flow

class BillRepository(private val billDao: BillDao) {

    fun getAllBills(): Flow<List<BillWithItems>> = billDao.getAllBillsWithItems()

    suspend fun getBillWithItems(billId: Long): BillWithItems? =
        billDao.getBillWithItems(billId)

    suspend fun saveBill(bill: Bill, items: List<BillItem>): Long =
        billDao.insertBillWithItems(bill, items)

    suspend fun updateBill(bill: Bill, items: List<BillItem>) =
        billDao.updateBillWithItems(bill, items)

    suspend fun deleteBill(billId: Long) = billDao.deleteBill(billId)
}
