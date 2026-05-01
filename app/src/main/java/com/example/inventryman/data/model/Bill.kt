package com.example.inventryman.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val billNumber: String = "",
    val patientName: String = "",
    val patientPhone: String = "",
    val doctorName: String = "",
    val wardRoom: String = "",
    val date: Long = System.currentTimeMillis(),
    // medicine items subtotal (after individual discounts)
    val subtotal: Double = 0.0,
    val discountTotal: Double = 0.0,
    // flat service charges
    val consultationCharge: Double = 0.0,
    val bloodTestCharge: Double = 0.0,
    val bedCharge: Double = 0.0,
    val nursingCharge: Double = 0.0,
    val surgeryCharge: Double = 0.0,
    val grandTotal: Double = 0.0
)
