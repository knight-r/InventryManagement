# InventryMan — Features & Roadmap

**App:** InventryMan  
**Client:** Sardar Hospital, Durjanipur Crossing, Drummondganj, Dist. Mirzapur – 231211  
**Platform (current):** Android (Jetpack Compose + Room + Kotlin)  
**Purpose:** Hospital patient billing and inventory management

---

## Implemented Features

### 1. Patient Bill Creation
- Patient details form:
  - **Patient Name** (mandatory)
  - Phone Number (optional)
  - Doctor Name (optional)
  - Ward / Room (optional)
- **Consultation Charge** field on the patient section
- Auto-generated Bill Number (format: `BILL-<timestamp>`)
- Bill date recorded automatically at time of creation

### 2. Service Charges
Flat-rate charge fields (all optional, hidden in summary if zero):
| Field | Description |
|---|---|
| Consultation Charge | Doctor consultation fee |
| Blood Test Charge | Pathology / lab work |
| Bed Charge | Bed/room occupancy fee |
| Nursing Charge | Nursing care fee |
| Surgery Charge | Operation / procedure fee |

### 3. Medicine Line Items
Dynamic, add/remove medicine list per bill:
- Medicine Name
- Quantity
- Unit Price (₹)
- Discount (% — optional, default 0)
- **Item Total** = Qty × Unit Price × (1 − Discount / 100) — auto-calculated
- Swipe or delete icon to remove an item
- "Add Medicine" button to append new rows

### 4. Bill Summary & Grand Total
Auto-calculated on every keystroke:
- **Medicine Total** = sum of all item totals (before discount)
- **Total Discount** = sum of all item-level discounts
- Individual service charges (shown only if > 0)
- **Grand Total** = (Medicine Total − Discount) + all service charges

### 5. Bill List Screen (Home)
- Scrollable list of all saved bills
- Each card shows: Patient Name, Bill Number, Date/Time, Doctor, item count, Grand Total
- Tap a card to open Bill Detail
- FAB (floating action button) to create a new bill
- Hamburger menu icon to open the navigation drawer

### 6. Bill Detail Screen (Receipt View)
- Full receipt-style layout
- Hospital header (name + address)
- Patient information block
- Service Charges section (only non-zero charges displayed)
- Itemized medicine table (Name | Qty | Unit Price | Disc% | Total)
- Totals block: Medicine Total, Discount, each charge, Grand Total
- **Language toggle**: English ↔ हिंदी — switches all labels, hospital name and address
- Action icons in top bar: **Edit**, **Share PDF**, **Print via Bluetooth**

### 7. Edit Bill
- Edit any existing bill from its detail screen
- Preserves the original Bill Number and creation date
- All fields pre-filled with saved values
- Saving updates the existing record (no duplicate bill created)

### 8. PDF Generation & Sharing
- PDF generated entirely on-device using the Android `PdfDocument` API (no external library)
- Contents: hospital header, bill number, date, patient info, service charges, medicine table, totals, thank-you footer
- Language-aware: PDF renders in whichever language is selected on the detail screen
- Hindi Devanagari renders correctly in PDF (system Noto fonts)
- Shared via Android `Intent.ACTION_SEND` → WhatsApp, Email, Drive, etc.
- PDF temporarily stored in app cache via `FileProvider`

### 9. Bluetooth Thermal Printer Support
- Paired Bluetooth device picker (bottom sheet)
- Prints in ESC/POS protocol (raw bytes) over RFCOMM
- Always prints in **English** (ESC/POS firmware cannot render Devanagari)
- Output: hospital header, patient info, medicine table, service charges, grand total, paper cut command
- Runs on a background thread; does not block UI

### 10. Bilingual Support (English / Hindi)
- All bill labels, section headers, and hospital info available in both languages
- Language selection is per-session on the Bill Detail screen
- PDF and on-screen view both respond to the toggle
- Implemented via `BillLanguage` enum + `HospitalInfo.labels(language)` helper

### 11. Navigation Drawer (Sidebar)
- Slide-in drawer accessible from the hamburger icon on the home screen
- **Home** — returns to the bill list
- **Developer** — opens the About screen
- App version displayed at the bottom of the drawer
- Hospital logo (`hospital_logo.png`) shown in the drawer header alongside app name

### 12. About / Developer Screen
- App logo (vector XML) + app name + version number
- Short description of the app and its features
- Developer info: Ayush Kushwaha, Software Engineer, Android App Developer
- **LinkedIn Profile** button — opens profile in LinkedIn app or browser
- Accessible via the navigation drawer

### 13. App Logo & Branding
- Custom vector XML launcher icon (`ic_launcher_foreground.xml`):
  - Bold medical cross (white) representing healthcare
  - Three receipt lines below the cross representing billing/inventory
  - Dark teal background (`#00695C`) — medical colour scheme
- Adaptive icon support (round, squircle, etc. based on launcher)
- Standalone `ic_app_logo.xml` (teal circle + cross + lines) used in the About screen

---

## Tech Stack (Android)

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + Repository) |
| Local Database | Room (SQLite) |
| Navigation | Navigation Compose |
| PDF | `android.graphics.pdf.PdfDocument` (built-in) |
| Bluetooth | Raw RFCOMM socket + ESC/POS byte commands |
| Async | Kotlin Coroutines + StateFlow |
| DI | Manual factory (no Hilt yet) |
| Build | Gradle KTS + KSP |

---

## Planned Enhancements

### Phase 5 — Inventory Management
- Medicine/supply stock tracking (add, edit, delete items)
- Automatic stock deduction when a bill containing a medicine is saved
- Low-stock threshold alerts (notification or in-app banner)
- Stock history log (who deducted, when, which bill)
- Reorder quantity suggestion

### Phase 6 — Patient Management
- Persistent patient database (name, phone, age, gender, blood group)
- Patient search / autocomplete when creating a bill
- Full bill history per patient
- Patient profile screen

### Phase 7 — Reports & Analytics
- Revenue dashboard: daily / weekly / monthly totals
- Most-billed medicines and services
- Doctor-wise billing report
- Export reports as PDF or CSV
- Chart visualisations (bar/line graphs)

### Phase 8 — Firebase & Cloud Sync
- Firebase Firestore as remote datastore
- Firebase Auth: role-based login (Admin, Cashier, Viewer)
- Offline-first: Room as local cache, Firestore as source-of-truth
- Conflict resolution strategy (last-write-wins or server timestamp)
- Multi-device access (use the app from multiple Android phones)
- Cloud backup and restore

### Phase 9 — Advanced Hospital Features
- OPD / IPD patient classification
- Doctor management (profiles, specialisations)
- Ward and bed assignment tracking
- Appointment / OPD scheduling
- Discharge summary generation (PDF)
- Medicine purchase orders / vendor management
- Barcode scanner support for medicine entry

### Phase 10 — Windows Desktop Application
See section below.

---

## Windows Desktop App — Specification Reference

When porting or rebuilding InventryMan as a Windows desktop application, this section captures what to replicate and how.

### Recommended Technology Options

| Option | Language | Best For |
|---|---|---|
| **Compose Multiplatform** (JetBrains) | Kotlin | Reuse Android Compose UI code directly; same ViewModel logic |
| WPF / WinUI 3 | C# / .NET | Deep Windows integration, native look and feel |
| Electron + React | JavaScript/TypeScript | Web-based UI in a desktop shell; easiest if web dev is preferred |

**Recommended:** Compose Multiplatform — same Kotlin + Jetpack Compose skill set, shared business logic (ViewModels, Room → SQLDelight), runs on Windows, macOS, Linux, and Android from one codebase.

### Core Screens to Replicate
1. **Bill List** — table/list view of all bills with search and date filter
2. **Create / Edit Bill** — form with patient details, service charges, dynamic medicine rows
3. **Bill Detail** — receipt preview with Print and Export PDF actions
4. **Inventory** (Phase 5) — stock table with add/edit/delete
5. **Patient List** (Phase 6) — searchable patient database
6. **Reports** (Phase 7) — charts and exportable tables
7. **Settings** — hospital info, language preference, printer config

### Desktop-Specific Features to Add
- **Keyboard shortcuts**: Ctrl+N (new bill), Ctrl+P (print), Ctrl+S (save), Ctrl+F (search)
- **Multi-window / multi-tab**: open several bills side-by-side
- **Larger layout**: sidebar always visible (no drawer needed), wider form layout
- **Direct USB / Network printer support** (not just Bluetooth)
- **CSV / Excel export** for reports
- **User login screen** (admin vs cashier role)
- **Auto-backup** to a local folder or network share

### Data Layer Considerations
- Android uses **Room (SQLite)**; on Desktop use **SQLDelight** (same SQL, multiplatform)
- If Firebase is added (Phase 8), the same Firestore SDK can sync both Android and Desktop
- Database schema is the same — see `Bill`, `BillItem` entities

### Bill Number / ID Format
Current: `BILL-<epoch-millis>` — keep the same format for cross-platform consistency.

### PDF Generation on Desktop
- Android uses `android.graphics.pdf.PdfDocument` which is Android-only
- On Desktop / JVM use **Apache PDFBox** or **iText** (open-source) for the same output
- Layout logic (column widths, font sizes) should be extracted into shared code

### Bluetooth → USB/Network Printing on Desktop
- ESC/POS printer can be connected via USB serial or network on Windows
- Use **JSSC** (Java Simple Serial Connector) or **javax.print** for USB serial
- Keep the same `buildEscPosData()` byte-building logic — it is platform-agnostic

---

## Data Model Summary

### `Bill` entity
| Column | Type | Notes |
|---|---|---|
| id | Long (PK) | Auto-generated |
| billNumber | String | `BILL-<timestamp>` |
| patientName | String | Mandatory |
| patientPhone | String | Optional |
| doctorName | String | Optional |
| wardRoom | String | Optional |
| date | Long | Epoch ms at creation |
| subtotal | Double | Medicine total before discount |
| discountTotal | Double | Sum of all item discounts |
| consultationCharge | Double | Flat charge |
| bloodTestCharge | Double | Flat charge |
| bedCharge | Double | Flat charge |
| nursingCharge | Double | Flat charge |
| surgeryCharge | Double | Flat charge |
| grandTotal | Double | Final payable amount |

### `BillItem` entity
| Column | Type | Notes |
|---|---|---|
| id | Long (PK) | Auto-generated |
| billId | Long (FK) | References `bills.id` |
| medicineName | String | |
| quantity | Int | |
| unitPrice | Double | |
| discount | Double | Percentage (0–100) |
| itemTotal | Double | qty × price × (1 − disc/100) |

---

*Last updated: May 2026*
