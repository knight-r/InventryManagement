package com.example.inventryman.util

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.util.Log
import com.example.inventryman.data.model.BillWithItems
import java.io.OutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object BluetoothPrintHelper {

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private const val TAG = "BluetoothPrintHelper"

    @SuppressLint("MissingPermission")
    fun getPairedDevices(context: Context): List<BluetoothDevice> {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter ?: return emptyList()
        return try {
            adapter.bondedDevices?.toList() ?: emptyList()
        } catch (e: SecurityException) {
            Log.e(TAG, "Missing Bluetooth permission", e)
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    fun printBill(context: Context, deviceAddress: String, billWithItems: BillWithItems) {
        Thread {
            var socket: BluetoothSocket? = null
            try {
                val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
                val device = manager.adapter.getRemoteDevice(deviceAddress)
                socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
                manager.adapter.cancelDiscovery()
                socket.connect()
                val out: OutputStream = socket.outputStream
                out.write(buildEscPosData(billWithItems))
                out.flush()
            } catch (e: Exception) {
                Log.e(TAG, "Printing failed", e)
            } finally {
                try { socket?.close() } catch (_: Exception) {}
            }
        }.start()
    }

    private fun buildEscPosData(bwi: BillWithItems): ByteArray {
        val bill = bwi.bill
        val labels = HospitalInfo.LABELS_EN  // ESC/POS thermal printers can't render Devanagari
        val currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"))
        val dateStr = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(Date(bill.date))

        val bytes = mutableListOf<Byte>()
        fun cmd(vararg b: Int) = b.forEach { bytes.add(it.toByte()) }
        fun text(s: String) = s.toByteArray(Charsets.US_ASCII).forEach { bytes.add(it) }
        fun lf() = bytes.add(0x0A.toByte())

        cmd(0x1B, 0x40)                   // ESC @ — init
        cmd(0x1B, 0x61, 0x01)             // ESC a 1 — center
        cmd(0x1B, 0x45, 0x01)             // ESC E 1 — bold on
        text(HospitalInfo.NAME_EN); lf()
        cmd(0x1B, 0x45, 0x00)             // ESC E 0 — bold off
        // Address split across two lines for 32-char width
        text("Durjanipur Crossing, Drummondganj"); lf()
        text("Dist.- Mirzapur - 231211"); lf()
        text("--------------------------------"); lf()
        cmd(0x1B, 0x45, 0x01)
        text(labels.hospitalBill); lf()
        cmd(0x1B, 0x45, 0x00)
        text(bill.billNumber); lf()
        text(dateStr); lf()
        text("--------------------------------"); lf()
        cmd(0x1B, 0x61, 0x00)             // ESC a 0 — left align
        text("${labels.name.padEnd(8)}: ${bill.patientName}"); lf()
        if (bill.patientPhone.isNotBlank()) { text("${labels.phone.padEnd(8)}: ${bill.patientPhone}"); lf() }
        if (bill.doctorName.isNotBlank()) { text("${labels.doctor.padEnd(8)}: Dr. ${bill.doctorName}"); lf() }
        if (bill.wardRoom.isNotBlank()) { text("${labels.wardRoom.padEnd(8)}: ${bill.wardRoom}"); lf() }
        text("--------------------------------"); lf()
        cmd(0x1B, 0x45, 0x01)
        text("${labels.medicine.padEnd(16)}${labels.qty.padEnd(4)}${labels.price.padEnd(8)}${labels.total}"); lf()
        cmd(0x1B, 0x45, 0x00)
        text("--------------------------------"); lf()

        bwi.items.forEach { item ->
            val name  = item.medicineName.take(14).padEnd(14)
            val qty   = "${item.quantity}".padEnd(4)
            val price = currency.format(item.unitPrice).take(8).padEnd(8)
            val total = currency.format(item.itemTotal).take(8)
            text("$name $qty $price $total"); lf()
            if (item.discount > 0) { text("  ${labels.disc}: ${item.discount.toInt()}%"); lf() }
        }

        text("--------------------------------"); lf()
        text("${labels.medicineTotal.padEnd(20)}${currency.format(bill.subtotal)}"); lf()
        if (bill.discountTotal > 0) {
            text("${labels.discount.padEnd(20)}-${currency.format(bill.discountTotal)}"); lf()
        }
        // service charges
        listOf(
            labels.consultationCharge to bill.consultationCharge,
            labels.bloodTestCharge    to bill.bloodTestCharge,
            labels.bedCharge          to bill.bedCharge,
            labels.nursingCharge      to bill.nursingCharge,
            labels.surgeryCharge      to bill.surgeryCharge
        ).filter { it.second > 0.0 }.forEach { (label, amount) ->
            text("${label.take(18).padEnd(20)}${currency.format(amount)}"); lf()
        }
        cmd(0x1B, 0x45, 0x01)
        text("${labels.grandTotal.padEnd(20)}${currency.format(bill.grandTotal)}"); lf()
        cmd(0x1B, 0x45, 0x00)
        text("--------------------------------"); lf()
        cmd(0x1B, 0x61, 0x01)
        text(labels.thankYou.take(32)); lf()
        lf(); lf(); lf()
        cmd(0x1D, 0x56, 0x00)             // GS V 0 — full cut

        return bytes.toByteArray()
    }
}
