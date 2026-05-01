package com.example.inventryman.util

enum class BillLanguage { ENGLISH, HINDI }

data class BillLabels(
    val hospitalBill: String,
    val patientInfo: String,
    val name: String,
    val phone: String,
    val doctor: String,
    val wardRoom: String,
    val serviceCharges: String,
    val consultationCharge: String,
    val bloodTestCharge: String,
    val bedCharge: String,
    val nursingCharge: String,
    val surgeryCharge: String,
    val medicines: String,
    val medicine: String,
    val qty: String,
    val price: String,
    val disc: String,
    val total: String,
    val medicineTotal: String,
    val discount: String,
    val grandTotal: String,
    val thankYou: String
)

object HospitalInfo {
    const val NAME_EN = "Sardar Hospital"
    const val NAME_HI = "सरदार हॉस्पिटल"

    const val ADDRESS_EN = "Durjanipur Crossing (Near Indian Petrol Pump), Drummondganj, Dist.- Mirzapur - 231211"
    const val ADDRESS_HI = "दुर्जनीपुर क्रॉसिंग (इंडियन पेट्रोल पंप के पास), ड्रमंडगंज, जिला - मिर्जापुर - 231211"

    val LABELS_EN = BillLabels(
        hospitalBill = "HOSPITAL BILL",
        patientInfo = "Patient Information",
        name = "Name",
        phone = "Phone",
        doctor = "Doctor",
        wardRoom = "Ward / Room",
        serviceCharges = "Service Charges",
        consultationCharge = "Consultation",
        bloodTestCharge = "Blood Test",
        bedCharge = "Bed Charge",
        nursingCharge = "Nursing Charge",
        surgeryCharge = "Surgery Charge",
        medicines = "Medicines",
        medicine = "Medicine",
        qty = "Qty",
        price = "Price",
        disc = "Disc%",
        total = "Total",
        medicineTotal = "Medicine Total",
        discount = "Discount",
        grandTotal = "Grand Total",
        thankYou = "Thank you for choosing Sardar Hospital"
    )

    val LABELS_HI = BillLabels(
        hospitalBill = "अस्पताल बिल",
        patientInfo = "रोगी की जानकारी",
        name = "नाम",
        phone = "फ़ोन",
        doctor = "डॉक्टर",
        wardRoom = "वार्ड / कमरा",
        serviceCharges = "सेवा शुल्क",
        consultationCharge = "परामर्श शुल्क",
        bloodTestCharge = "रक्त परीक्षण",
        bedCharge = "बेड शुल्क",
        nursingCharge = "नर्सिंग शुल्क",
        surgeryCharge = "ऑपरेशन शुल्क",
        medicines = "दवाइयाँ",
        medicine = "दवाई",
        qty = "मात्रा",
        price = "मूल्य",
        disc = "छूट%",
        total = "कुल",
        medicineTotal = "दवाई कुल",
        discount = "कुल छूट",
        grandTotal = "कुल राशि",
        thankYou = "सरदार हॉस्पिटल को चुनने के लिए धन्यवाद"
    )

    fun name(language: BillLanguage) = if (language == BillLanguage.ENGLISH) NAME_EN else NAME_HI
    fun address(language: BillLanguage) = if (language == BillLanguage.ENGLISH) ADDRESS_EN else ADDRESS_HI
    fun labels(language: BillLanguage) = if (language == BillLanguage.ENGLISH) LABELS_EN else LABELS_HI
}
