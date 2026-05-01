package com.example.inventryman.ui.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.inventryman.data.model.Bill
import com.example.inventryman.data.model.BillItem
import com.example.inventryman.data.model.BillWithItems
import com.example.inventryman.data.repository.BillRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BillItemDraft(
    val draftId: String = UUID.randomUUID().toString(),
    val medicineName: String = "",
    val quantity: String = "1",
    val unitPrice: String = "",
    val discount: String = "0"
) {
    val itemTotal: Double
        get() {
            val qty = quantity.toIntOrNull() ?: 0
            val price = unitPrice.toDoubleOrNull() ?: 0.0
            val disc = discount.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
            return qty * price * (1.0 - disc / 100.0)
        }
    val discountAmount: Double
        get() {
            val qty = quantity.toIntOrNull() ?: 0
            val price = unitPrice.toDoubleOrNull() ?: 0.0
            val disc = discount.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
            return qty * price * (disc / 100.0)
        }
}

data class CreateBillUiState(
    val editingBillId: Long? = null,
    val originalBillNumber: String = "",
    val originalDate: Long = System.currentTimeMillis(),
    // patient
    val patientName: String = "",
    val patientPhone: String = "",
    val doctorName: String = "",
    val wardRoom: String = "",
    // service charges
    val consultationCharge: String = "",
    val bloodTestCharge: String = "",
    val bedCharge: String = "",
    val nursingCharge: String = "",
    val surgeryCharge: String = "",
    // medicine items
    val items: List<BillItemDraft> = listOf(BillItemDraft()),
    val isSaving: Boolean = false,
    val error: String? = null
) {
    val isEditing: Boolean get() = editingBillId != null
    val medicineSubtotal: Double get() = items.sumOf { it.itemTotal }
    val totalDiscount: Double get() = items.sumOf { it.discountAmount }
    val chargesTotal: Double get() = listOf(
        consultationCharge, bloodTestCharge, bedCharge, nursingCharge, surgeryCharge
    ).sumOf { it.toDoubleOrNull() ?: 0.0 }
    val grandTotal: Double get() = medicineSubtotal + chargesTotal
}

class BillViewModel(private val repository: BillRepository) : ViewModel() {

    val allBills: StateFlow<List<BillWithItems>> = repository.getAllBills()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _createState = MutableStateFlow(CreateBillUiState())
    val createState: StateFlow<CreateBillUiState> = _createState.asStateFlow()

    private val _detailBill = MutableStateFlow<BillWithItems?>(null)
    val detailBill: StateFlow<BillWithItems?> = _detailBill.asStateFlow()

    fun loadBill(billId: Long) {
        viewModelScope.launch {
            _detailBill.value = repository.getBillWithItems(billId)
        }
    }

    fun loadBillForEditing(billId: Long) {
        viewModelScope.launch {
            val bwi = repository.getBillWithItems(billId) ?: return@launch
            _createState.update {
                CreateBillUiState(
                    editingBillId = bwi.bill.id,
                    originalBillNumber = bwi.bill.billNumber,
                    originalDate = bwi.bill.date,
                    patientName = bwi.bill.patientName,
                    patientPhone = bwi.bill.patientPhone,
                    doctorName = bwi.bill.doctorName,
                    wardRoom = bwi.bill.wardRoom,
                    consultationCharge = bwi.bill.consultationCharge.toInputString(),
                    bloodTestCharge = bwi.bill.bloodTestCharge.toInputString(),
                    bedCharge = bwi.bill.bedCharge.toInputString(),
                    nursingCharge = bwi.bill.nursingCharge.toInputString(),
                    surgeryCharge = bwi.bill.surgeryCharge.toInputString(),
                    items = bwi.items.map { item ->
                        BillItemDraft(
                            medicineName = item.medicineName,
                            quantity = item.quantity.toString(),
                            unitPrice = item.unitPrice.toString(),
                            discount = item.discount.toString()
                        )
                    }.ifEmpty { listOf(BillItemDraft()) }
                )
            }
        }
    }

    // patient fields
    fun updatePatientName(value: String) = _createState.update { it.copy(patientName = value) }
    fun updatePatientPhone(value: String) = _createState.update { it.copy(patientPhone = value) }
    fun updateDoctorName(value: String) = _createState.update { it.copy(doctorName = value) }
    fun updateWardRoom(value: String) = _createState.update { it.copy(wardRoom = value) }

    // charge fields
    fun updateConsultationCharge(value: String) = _createState.update { it.copy(consultationCharge = value) }
    fun updateBloodTestCharge(value: String) = _createState.update { it.copy(bloodTestCharge = value) }
    fun updateBedCharge(value: String) = _createState.update { it.copy(bedCharge = value) }
    fun updateNursingCharge(value: String) = _createState.update { it.copy(nursingCharge = value) }
    fun updateSurgeryCharge(value: String) = _createState.update { it.copy(surgeryCharge = value) }

    // medicine items
    fun addItem() = _createState.update { it.copy(items = it.items + BillItemDraft()) }

    fun removeItem(draftId: String) = _createState.update { state ->
        if (state.items.size > 1) state.copy(items = state.items.filter { it.draftId != draftId })
        else state
    }

    fun updateItem(draftId: String, updated: BillItemDraft) = _createState.update { state ->
        state.copy(items = state.items.map { if (it.draftId == draftId) updated else it })
    }

    fun saveBill(onSuccess: (Long) -> Unit) {
        val state = _createState.value
        if (state.patientName.isBlank()) {
            _createState.update { it.copy(error = "Patient name is required") }
            return
        }
        if (state.items.all { it.medicineName.isBlank() }) {
            _createState.update { it.copy(error = "Add at least one medicine") }
            return
        }
        _createState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val billItems = state.items
                .filter { it.medicineName.isNotBlank() }
                .map {
                    BillItem(
                        medicineName = it.medicineName,
                        quantity = it.quantity.toIntOrNull() ?: 1,
                        unitPrice = it.unitPrice.toDoubleOrNull() ?: 0.0,
                        discount = it.discount.toDoubleOrNull() ?: 0.0,
                        itemTotal = it.itemTotal
                    )
                }

            val resultId: Long
            if (state.editingBillId != null) {
                val bill = Bill(
                    id = state.editingBillId,
                    billNumber = state.originalBillNumber,
                    date = state.originalDate,
                    patientName = state.patientName,
                    patientPhone = state.patientPhone,
                    doctorName = state.doctorName,
                    wardRoom = state.wardRoom,
                    consultationCharge = state.consultationCharge.toDoubleOrNull() ?: 0.0,
                    bloodTestCharge = state.bloodTestCharge.toDoubleOrNull() ?: 0.0,
                    bedCharge = state.bedCharge.toDoubleOrNull() ?: 0.0,
                    nursingCharge = state.nursingCharge.toDoubleOrNull() ?: 0.0,
                    surgeryCharge = state.surgeryCharge.toDoubleOrNull() ?: 0.0,
                    subtotal = state.medicineSubtotal,
                    discountTotal = state.totalDiscount,
                    grandTotal = state.grandTotal
                )
                repository.updateBill(bill, billItems)
                resultId = state.editingBillId
            } else {
                val billNumber = "BILL-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault()).format(Date())}"
                val bill = Bill(
                    billNumber = billNumber,
                    patientName = state.patientName,
                    patientPhone = state.patientPhone,
                    doctorName = state.doctorName,
                    wardRoom = state.wardRoom,
                    consultationCharge = state.consultationCharge.toDoubleOrNull() ?: 0.0,
                    bloodTestCharge = state.bloodTestCharge.toDoubleOrNull() ?: 0.0,
                    bedCharge = state.bedCharge.toDoubleOrNull() ?: 0.0,
                    nursingCharge = state.nursingCharge.toDoubleOrNull() ?: 0.0,
                    surgeryCharge = state.surgeryCharge.toDoubleOrNull() ?: 0.0,
                    subtotal = state.medicineSubtotal,
                    discountTotal = state.totalDiscount,
                    grandTotal = state.grandTotal
                )
                resultId = repository.saveBill(bill, billItems)
            }

            _createState.update { it.copy(isSaving = false) }
            resetForm()
            onSuccess(resultId)
        }
    }

    fun resetForm() = _createState.update { CreateBillUiState() }
    fun clearError() = _createState.update { it.copy(error = null) }

    fun deleteBill(billId: Long) {
        viewModelScope.launch { repository.deleteBill(billId) }
    }

    class Factory(private val repository: BillRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            BillViewModel(repository) as T
    }
}

private fun Double.toInputString() = if (this == 0.0) "" else this.toString()
