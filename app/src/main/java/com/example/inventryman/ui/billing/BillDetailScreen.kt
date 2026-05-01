package com.example.inventryman.ui.billing

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.inventryman.data.model.BillItem
import com.example.inventryman.data.model.BillWithItems
import com.example.inventryman.util.BillLanguage
import com.example.inventryman.util.BluetoothPrintHelper
import com.example.inventryman.util.HospitalInfo
import com.example.inventryman.util.PdfGenerator
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillDetailScreen(
    billId: Long,
    viewModel: BillViewModel,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit = {}
) {
    val context = LocalContext.current
    val billWithItems by viewModel.detailBill.collectAsState()
    var showPrinterSheet by remember { mutableStateOf(false) }
    var language by remember { mutableStateOf(BillLanguage.ENGLISH) }

    LaunchedEffect(billId) { viewModel.loadBill(billId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bill Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    billWithItems?.let { bwi ->
                        IconButton(onClick = { onEdit(bwi.bill.id) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Bill")
                        }
                        IconButton(onClick = { sharePdf(context, bwi, language) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share PDF")
                        }
                        IconButton(onClick = { showPrinterSheet = true }) {
                            Icon(Icons.Default.Print, contentDescription = "Print")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (billWithItems == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                // Language toggle
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    SegmentedButton(
                        selected = language == BillLanguage.ENGLISH,
                        onClick = { language = BillLanguage.ENGLISH },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("English") }
                    SegmentedButton(
                        selected = language == BillLanguage.HINDI,
                        onClick = { language = BillLanguage.HINDI },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("हिंदी") }
                }

                BillContent(
                    billWithItems = billWithItems!!,
                    language = language,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                )
            }
        }
    }

    if (showPrinterSheet) {
        BluetoothPrinterSheet(
            billWithItems = billWithItems,
            language = language,
            onDismiss = { showPrinterSheet = false }
        )
    }
}

@Composable
private fun BillContent(
    billWithItems: BillWithItems,
    language: BillLanguage,
    modifier: Modifier = Modifier
) {
    val bill = billWithItems.bill
    val labels = HospitalInfo.labels(language)
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Hospital header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                HospitalInfo.name(language),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                HospitalInfo.address(language),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                labels.hospitalBill,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                bill.billNumber,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                dateFormat.format(Date(bill.date)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider()

        // Patient info
        InfoSection(title = labels.patientInfo) {
            InfoRow(labels.name, bill.patientName)
            if (bill.patientPhone.isNotBlank()) InfoRow(labels.phone, bill.patientPhone)
            if (bill.doctorName.isNotBlank()) InfoRow(labels.doctor, "Dr. ${bill.doctorName}")
            if (bill.wardRoom.isNotBlank()) InfoRow(labels.wardRoom, bill.wardRoom)
        }

        // Service charges (show only non-zero)
        val charges = listOf(
            labels.consultationCharge to bill.consultationCharge,
            labels.bloodTestCharge    to bill.bloodTestCharge,
            labels.bedCharge          to bill.bedCharge,
            labels.nursingCharge      to bill.nursingCharge,
            labels.surgeryCharge      to bill.surgeryCharge
        ).filter { it.second > 0.0 }

        if (charges.isNotEmpty()) {
            HorizontalDivider()
            InfoSection(title = labels.serviceCharges) {
                charges.forEach { (label, amount) ->
                    ChargeRow(label = label, value = currencyFormat.format(amount))
                }
            }
        }

        HorizontalDivider()

        // Items table
        Text(labels.medicines, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        Row(Modifier.fillMaxWidth()) {
            Text(labels.medicine, Modifier.weight(3f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(labels.qty,      Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(labels.price,    Modifier.weight(2f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(labels.disc,     Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(labels.total,    Modifier.weight(2f), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider()

        billWithItems.items.forEach { item ->
            BillItemRow(item = item, currencyFormat = currencyFormat)
            HorizontalDivider(thickness = 0.5.dp)
        }

        // Totals
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            TotalRow(labels.medicineTotal, currencyFormat.format(bill.subtotal))
            if (bill.discountTotal > 0) {
                TotalRow(labels.discount, "- ${currencyFormat.format(bill.discountTotal)}", isDiscount = true)
            }
            HorizontalDivider()
            TotalRow(labels.grandTotal, currencyFormat.format(bill.grandTotal), isBold = true)
        }

        Spacer(Modifier.height(16.dp))
        Text(
            labels.thankYou,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text("$label:", modifier = Modifier.weight(1.5f), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, modifier = Modifier.weight(2f), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ChargeRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun BillItemRow(item: BillItem, currencyFormat: NumberFormat) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(item.medicineName,                   Modifier.weight(3f), style = MaterialTheme.typography.bodySmall)
        Text("${item.quantity}",                  Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(currencyFormat.format(item.unitPrice), Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
        Text("${item.discount.toInt()}%",          Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(currencyFormat.format(item.itemTotal), Modifier.weight(2f), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TotalRow(label: String, value: String, isBold: Boolean = false, isDiscount: Boolean = false) {
    val style = if (isBold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium
    val color = when {
        isDiscount -> MaterialTheme.colorScheme.error
        isBold     -> MaterialTheme.colorScheme.primary
        else       -> MaterialTheme.colorScheme.onSurface
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = style, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, color = color)
        Text(value, style = style, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BluetoothPrinterSheet(
    billWithItems: BillWithItems?,
    language: BillLanguage,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val pairedDevices = remember { BluetoothPrintHelper.getPairedDevices(context) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Select Bluetooth Printer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))

            if (pairedDevices.isEmpty()) {
                Text(
                    "No paired Bluetooth devices found.\nPair your printer in Android Bluetooth settings first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                pairedDevices.forEach { device ->
                    OutlinedButton(
                        onClick = {
                            if (billWithItems != null) {
                                BluetoothPrintHelper.printBill(context, device.address, billWithItems)
                            }
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(device.name ?: device.address)
                    }
                }
            }
        }
    }
}

private fun sharePdf(context: Context, billWithItems: BillWithItems, language: BillLanguage) {
    val uri = PdfGenerator.generateBillPdf(context, billWithItems, language)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share Bill PDF"))
}
