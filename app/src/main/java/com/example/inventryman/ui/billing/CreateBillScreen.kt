package com.example.inventryman.ui.billing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBillScreen(
    viewModel: BillViewModel,
    onBillSaved: (Long) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.createState.collectAsState()
    val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Edit Bill" else "New Bill") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── PATIENT DETAILS ──────────────────────────────────────────
            SectionHeader("Patient Details")

            LabeledField(label = "Patient Name", mandatory = true) {
                OutlinedTextField(
                    value = state.patientName,
                    onValueChange = viewModel::updatePatientName,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = state.error != null && state.patientName.isBlank()
                )
            }

            TwoColumnRow {
                LabeledField("Phone") {
                    OutlinedTextField(
                        value = state.patientPhone,
                        onValueChange = viewModel::updatePatientPhone,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                    )
                }
                LabeledField("Doctor Name") {
                    OutlinedTextField(
                        value = state.doctorName,
                        onValueChange = viewModel::updateDoctorName,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            TwoColumnRow {
                LabeledField("Ward / Room") {
                    OutlinedTextField(
                        value = state.wardRoom,
                        onValueChange = viewModel::updateWardRoom,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                LabeledField("Consultation Charge") {
                    OutlinedTextField(
                        value = state.consultationCharge,
                        onValueChange = viewModel::updateConsultationCharge,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }

            // ── SERVICE CHARGES ──────────────────────────────────────────
            SectionHeader("Service Charges")

            TwoColumnRow {
                LabeledField("Blood Test Charge") {
                    OutlinedTextField(
                        value = state.bloodTestCharge,
                        onValueChange = viewModel::updateBloodTestCharge,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                LabeledField("Bed Charge") {
                    OutlinedTextField(
                        value = state.bedCharge,
                        onValueChange = viewModel::updateBedCharge,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }

            TwoColumnRow {
                LabeledField("Nursing Charge") {
                    OutlinedTextField(
                        value = state.nursingCharge,
                        onValueChange = viewModel::updateNursingCharge,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                LabeledField("Surgery Charge") {
                    OutlinedTextField(
                        value = state.surgeryCharge,
                        onValueChange = viewModel::updateSurgeryCharge,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }

            // ── MEDICINES ────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Medicines",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = viewModel::addItem) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Medicine")
                }
            }

            state.items.forEachIndexed { index, item ->
                MedicineItemCard(
                    item = item,
                    index = index + 1,
                    onUpdate = { viewModel.updateItem(item.draftId, it) },
                    onRemove = { viewModel.removeItem(item.draftId) },
                    canRemove = state.items.size > 1
                )
            }

            // ── BILL SUMMARY ─────────────────────────────────────────────
            HorizontalDivider()
            SectionHeader("Bill Summary")

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SummaryRow("Medicine Total", currency.format(state.medicineSubtotal))
                if (state.totalDiscount > 0) {
                    SummaryRow(
                        "Medicine Discount",
                        "- ${currency.format(state.totalDiscount)}",
                        valueColor = MaterialTheme.colorScheme.error
                    )
                }
                if ((state.consultationCharge.toDoubleOrNull() ?: 0.0) > 0)
                    SummaryRow("Consultation", currency.format(state.consultationCharge.toDoubleOrNull() ?: 0.0))
                if ((state.bloodTestCharge.toDoubleOrNull() ?: 0.0) > 0)
                    SummaryRow("Blood Test", currency.format(state.bloodTestCharge.toDoubleOrNull() ?: 0.0))
                if ((state.bedCharge.toDoubleOrNull() ?: 0.0) > 0)
                    SummaryRow("Bed Charge", currency.format(state.bedCharge.toDoubleOrNull() ?: 0.0))
                if ((state.nursingCharge.toDoubleOrNull() ?: 0.0) > 0)
                    SummaryRow("Nursing Charge", currency.format(state.nursingCharge.toDoubleOrNull() ?: 0.0))
                if ((state.surgeryCharge.toDoubleOrNull() ?: 0.0) > 0)
                    SummaryRow("Surgery Charge", currency.format(state.surgeryCharge.toDoubleOrNull() ?: 0.0))

                HorizontalDivider()
                SummaryRow(
                    "Grand Total",
                    currency.format(state.grandTotal),
                    isBold = true,
                    valueColor = MaterialTheme.colorScheme.primary
                )
            }

            if (state.error != null) {
                Text(
                    state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { viewModel.saveBill(onBillSaved) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (state.isEditing) "Save Changes" else "Generate Bill")
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// ── Reusable composables ──────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
private fun LabeledField(
    label: String,
    mandatory: Boolean = false,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (mandatory) {
            Text(buildAnnotatedString {
                append(label)
                withStyle(SpanStyle(color = Color.Red, fontWeight = FontWeight.Bold)) { append(" *") }
            }, style = MaterialTheme.typography.labelMedium)
        } else {
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
        content()
    }
}

@Composable
private fun TwoColumnRow(content: @Composable RowScope.() -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content()
    }
}

// Extension so each child fills half the row
@Composable
private fun RowScope.LabeledField(label: String, mandatory: Boolean = false, content: @Composable () -> Unit) {
    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (mandatory) {
            Text(buildAnnotatedString {
                append(label)
                withStyle(SpanStyle(color = Color.Red, fontWeight = FontWeight.Bold)) { append(" *") }
            }, style = MaterialTheme.typography.labelMedium)
        } else {
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
        content()
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    val weight = if (isBold) FontWeight.Bold else FontWeight.Normal
    val style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = style, fontWeight = weight)
        Text(value, style = style, fontWeight = weight, color = valueColor)
    }
}

@Composable
private fun MedicineItemCard(
    item: BillItemDraft,
    index: Int,
    onUpdate: (BillItemDraft) -> Unit,
    onRemove: () -> Unit,
    canRemove: Boolean
) {
    val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Item $index", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                if (canRemove) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            LabeledField("Medicine Name") {
                OutlinedTextField(
                    value = item.medicineName,
                    onValueChange = { onUpdate(item.copy(medicineName = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Qty", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = item.quantity,
                        onValueChange = { onUpdate(item.copy(quantity = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Column(Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Unit Price (₹)", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = item.unitPrice,
                        onValueChange = { onUpdate(item.copy(unitPrice = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Disc %", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = item.discount,
                        onValueChange = { onUpdate(item.copy(discount = it)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            }

            Text(
                "Total: ${currency.format(item.itemTotal)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
