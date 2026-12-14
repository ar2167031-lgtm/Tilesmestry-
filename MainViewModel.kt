package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.local.BillEntity
import com.example.data.local.BillLineItem
import com.example.data.local.CustomerEntity
import com.example.data.local.EnquiryEntity
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.SubscriptionPlanEntity
import com.example.data.local.UserEntity
import com.example.data.local.WorkRateEntity
import com.example.data.repository.TileMistriRepository
import com.example.util.AppLang
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.roundToLong

data class CalcAreaItem(
    val id: Long = System.nanoTime(),
    val name: String,
    val lengthFt: Double,
    val lengthIn: Double,
    val widthFt: Double,
    val widthIn: Double,
    val sqft: Double,
    val isDeduction: Boolean
)

data class CalcExtraItem(
    val id: Long = System.nanoTime(),
    val title: String,
    val qty: Double,
    val unit: String,
    val rate: Double
) {
    val amount: Double get() = qty * rate
}

enum class DoorWindowUnitType {
    SQFT,
    RFT
}

data class DoorWindowEntry(
    val id: Long = System.nanoTime(),
    val title: String,
    val unitType: DoorWindowUnitType,
    val length: Double,
    val height: Double = 0.0,
    val quantity: Double = 1.0,
    val rate: Double = 0.0
) {
    val totalMeasurement: Double
        get() = when (unitType) {
            DoorWindowUnitType.SQFT -> length * height * quantity
            DoorWindowUnitType.RFT -> length * quantity
        }

    val totalAmount: Double
        get() = totalMeasurement * rate
}

data class CalculatorState(
    val areas: List<CalcAreaItem> = emptyList(),
    val doorWindowEntries: List<DoorWindowEntry> = emptyList(),
    val tileRatePerSqft: Double = 18.0,
    val tileWidthIn: Double = 24.0,
    val tileLengthIn: Double = 24.0,
    val tilesPerBox: Int = 4,
    val wastagePercent: Double = 10.0,
    val extras: List<CalcExtraItem> = emptyList()
) {
    val areasGrossSqft: Double
        get() = areas.sumOf { if (it.isDeduction) -it.sqft else it.sqft }

    val doorWindowSqftTotal: Double
        get() = doorWindowEntries
            .filter { it.unitType == DoorWindowUnitType.SQFT }
            .sumOf { it.totalMeasurement }

    val doorWindowSqftAmount: Double
        get() = doorWindowEntries
            .filter { it.unitType == DoorWindowUnitType.SQFT }
            .sumOf { it.totalAmount }

    val doorWindowRftTotal: Double
        get() = doorWindowEntries
            .filter { it.unitType == DoorWindowUnitType.RFT }
            .sumOf { it.totalMeasurement }

    val doorWindowRftAmount: Double
        get() = doorWindowEntries
            .filter { it.unitType == DoorWindowUnitType.RFT }
            .sumOf { it.totalAmount }

    val netSqft: Double
        get() = (areasGrossSqft - doorWindowSqftTotal).coerceAtLeast(0.0)

    val tileLaborCost: Double
        get() {
            val baseAreasSqft = areasGrossSqft.coerceAtLeast(0.0)
            if (baseAreasSqft <= 0.0) return 0.0
            val sqftDeductionCost = doorWindowEntries
                .filter { it.unitType == DoorWindowUnitType.SQFT }
                .sumOf { if (it.rate > 0.0) it.totalAmount else it.totalMeasurement * tileRatePerSqft }
            return (baseAreasSqft * tileRatePerSqft - sqftDeductionCost).coerceAtLeast(0.0)
        }

    val extraCost: Double
        get() = extras.sumOf { it.amount }

    val grandTotal: Double
        get() = tileLaborCost + extraCost + doorWindowRftAmount

    val totalTilesNeeded: Int
        get() {
            val singleTileSqft = (tileWidthIn * tileLengthIn) / 144.0
            if (singleTileSqft <= 0.0 || netSqft <= 0.0) return 0
            val withWastage = netSqft * (1.0 + wastagePercent / 100.0)
            return ceil(withWastage / singleTileSqft).toInt()
        }

    val totalBoxesNeeded: Int
        get() = if (tilesPerBox <= 0 || totalTilesNeeded <= 0) 0 else ceil(totalTilesNeeded.toDouble() / tilesPerBox).toInt()
}

data class CustomerSummary(
    val customer: CustomerEntity,
    val totalBilled: Double,
    val totalPaid: Double
) {
    val pendingDue: Double get() = (totalBilled - totalPaid).coerceAtLeast(0.0)
}

data class DashboardStats(
    val customerCount: Int = 0,
    val billCount: Int = 0,
    val totalBilled: Double = 0.0,
    val totalPaid: Double = 0.0,
    val pendingDue: Double = 0.0,
    val newEnquiriesCount: Int = 0,
    val photoCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    val repository = TileMistriRepository(db)
    private val prefs = application.getSharedPreferences("tile_mistri_prefs", Context.MODE_PRIVATE)

    private val _lang = MutableStateFlow(
        if (prefs.getString("lang", "hi") == "en") AppLang.EN else AppLang.HI
    )
    val lang: StateFlow<AppLang> = _lang.asStateFlow()

    private val _currentUserId = MutableStateFlow<Long?>(null)
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _calcState = MutableStateFlow(CalculatorState())
    val calcState: StateFlow<CalculatorState> = _calcState.asStateFlow()

    private val _pendingBillItems = MutableStateFlow<List<BillLineItem>?>(null)
    val pendingBillItems: StateFlow<List<BillLineItem>?> = _pendingBillItems.asStateFlow()

    private val _preselectedCustomerId = MutableStateFlow<Long?>(null)
    val preselectedCustomerId: StateFlow<Long?> = _preselectedCustomerId.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = _currentUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(null) else repository.observeUser(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val appSettings: StateFlow<AppSettingsEntity> = repository.observeAppSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    val rates: StateFlow<List<WorkRateEntity>> = _currentUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeRates(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<CustomerEntity>> = _currentUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeCustomers(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bills: StateFlow<List<BillEntity>> = _currentUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeBills(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gallery: StateFlow<List<GalleryPhotoEntity>> = _currentUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeGallery(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val enquiries: StateFlow<List<EnquiryEntity>> = _currentUserId
        .flatMapLatest { uid -> if (uid == null) flowOf(emptyList()) else repository.observeEnquiries(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerSummaries: StateFlow<List<CustomerSummary>> = customers
        .flatMapLatest { custList ->
            bills.map { billList ->
                custList.map { c ->
                    val cBills = billList.filter { it.customerId == c.id }
                    CustomerSummary(
                        customer = c,
                        totalBilled = cBills.sumOf { it.totalAmount },
                        totalPaid = cBills.sumOf { it.paidAmount }
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardStats: StateFlow<DashboardStats> = kotlinx.coroutines.flow.combine(
        customers,
        bills,
        enquiries,
        gallery
    ) { custs, billList, enqList, photos ->
        val totalBilled = billList.sumOf { it.totalAmount }
        val totalPaid = billList.sumOf { it.paidAmount }
        DashboardStats(
            customerCount = custs.size,
            billCount = billList.size,
            totalBilled = totalBilled,
            totalPaid = totalPaid,
            pendingDue = (totalBilled - totalPaid).coerceAtLeast(0.0),
            newEnquiriesCount = enqList.count { it.status == "new" },
            photoCount = photos.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // Admin Flows
    val allMasons: StateFlow<List<UserEntity>> = repository.observeAllMasons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val plans: StateFlow<List<SubscriptionPlanEntity>> = repository.observePlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val totalBillCount: StateFlow<Int> = repository.observeTotalBillCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val totalCustomerCount: StateFlow<Int> = repository.observeTotalCustomerCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val totalEnquiryCount: StateFlow<Int> = repository.observeTotalEnquiryCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val savedId = prefs.getLong("logged_user_id", -1L)
            if (savedId > 0L) {
                val user = repository.getUserById(savedId)
                if (user != null && user.isActive) {
                    _currentUserId.value = user.id
                }
            }
            _isReady.value = true
        }
    }

    fun toggleLanguage() {
        val next = if (_lang.value == AppLang.HI) AppLang.EN else AppLang.HI
        _lang.value = next
        prefs.edit().putString("lang", next.code).apply()
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun login(phone: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            repository.login(phone, password)
                .onSuccess { user ->
                    prefs.edit().putLong("logged_user_id", user.id).apply()
                    _currentUserId.value = user.id
                }
                .onFailure { err ->
                    _authError.value = err.message
                }
        }
    }

    fun registerMason(name: String, phone: String, city: String, password: String) {
        viewModelScope.launch {
            _authError.value = null
            repository.registerMason(name, phone, city, password)
                .onSuccess { user ->
                    prefs.edit().putLong("logged_user_id", user.id).apply()
                    _currentUserId.value = user.id
                    _toastMessage.value = if (_lang.value == AppLang.HI) "खाता बन गया! स्वागत है" else "Account created! Welcome"
                }
                .onFailure { err ->
                    _authError.value = err.message
                }
        }
    }

    fun logout() {
        prefs.edit().remove("logged_user_id").apply()
        _currentUserId.value = null
    }

    // --- Profile ---
    fun updateProfile(
        name: String,
        phone: String,
        whatsapp: String,
        city: String,
        experienceYears: Int,
        bio: String,
        slug: String,
        pickedPhotoUri: Uri?,
        newPassword: String
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            var photoPath = user.photoPath
            if (pickedPhotoUri != null) {
                val saved = ImageStorageHelper.savePickedImage(getApplication(), pickedPhotoUri, maxDimension = 720)
                if (saved != null) {
                    if (photoPath.isNotBlank()) ImageStorageHelper.deleteImageFile(photoPath)
                    photoPath = saved
                }
            }
            repository.updateMasonProfile(
                currentUser = user,
                name = name,
                rawPhone = phone,
                rawWhatsapp = whatsapp,
                city = city,
                experienceYears = experienceYears,
                bio = bio,
                rawSlug = slug,
                photoPath = photoPath,
                newPassword = newPassword
            ).onSuccess {
                _toastMessage.value = if (_lang.value == AppLang.HI) "प्रोफाइल सेव हो गई!" else "Profile saved!"
            }.onFailure {
                _toastMessage.value = it.message
            }
        }
    }

    // --- Rates ---
    fun saveRate(id: Long, title: String, unit: String, rate: Double) {
        val uid = _currentUserId.value ?: return
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveRate(WorkRateEntity(id = id, masonId = uid, title = title.trim(), unit = unit, rate = rate))
            _toastMessage.value = if (_lang.value == AppLang.HI) "रेट सेव हो गया" else "Rate saved"
        }
    }

    fun deleteRate(id: Long) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch { repository.deleteRate(id, uid) }
    }

    // --- Customers ---
    fun saveCustomer(id: Long, name: String, phone: String, address: String, notes: String) {
        val uid = _currentUserId.value ?: return
        if (name.isBlank() || phone.isBlank()) {
            _toastMessage.value = if (_lang.value == AppLang.HI) "नाम और नंबर जरूरी है" else "Name and phone required"
            return
        }
        viewModelScope.launch {
            repository.saveCustomer(
                CustomerEntity(
                    id = id,
                    masonId = uid,
                    name = name.trim(),
                    phone = phone,
                    address = address.trim(),
                    notes = notes.trim()
                )
            )
            _toastMessage.value = if (_lang.value == AppLang.HI) "ग्राहक सेव हो गया" else "Customer saved"
        }
    }

    fun deleteCustomer(id: Long) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch { repository.deleteCustomer(id, uid) }
    }

    // --- Calculator ---
    fun addCalcArea(name: String, lf: Double, li: Double, wf: Double, wi: Double, isDeduction: Boolean) {
        val len = lf + li / 12.0
        val wid = wf + wi / 12.0
        val sqft = len * wid
        if (sqft <= 0.0) {
            _toastMessage.value = if (_lang.value == AppLang.HI) "सही लंबाई और चौड़ाई डालें" else "Enter valid length & width"
            return
        }
        val label = name.trim().ifBlank { "Area ${_calcState.value.areas.size + 1}" }
        _calcState.update {
            it.copy(
                areas = it.areas + CalcAreaItem(
                    name = label,
                    lengthFt = lf,
                    lengthIn = li,
                    widthFt = wf,
                    widthIn = wi,
                    sqft = sqft,
                    isDeduction = isDeduction
                )
            )
        }
    }

    fun removeCalcArea(id: Long) {
        _calcState.update { it.copy(areas = it.areas.filterNot { a -> a.id == id }) }
    }

    fun updateCalcRate(rate: Double) {
        _calcState.update { it.copy(tileRatePerSqft = rate.coerceAtLeast(0.0)) }
    }

    fun updateBoxParams(widthIn: Double, lengthIn: Double, perBox: Int, wastagePct: Double) {
        _calcState.update {
            it.copy(
                tileWidthIn = widthIn,
                tileLengthIn = lengthIn,
                tilesPerBox = perBox,
                wastagePercent = wastagePct
            )
        }
    }

    fun addCalcExtra(title: String, qty: Double, unit: String, rate: Double) {
        if (title.isBlank() || qty <= 0.0) {
            _toastMessage.value = if (_lang.value == AppLang.HI) "काम और मात्रा डालें" else "Enter work title & qty"
            return
        }
        _calcState.update {
            it.copy(extras = it.extras + CalcExtraItem(title = title.trim(), qty = qty, unit = unit, rate = rate))
        }
    }

    fun removeCalcExtra(id: Long) {
        _calcState.update { it.copy(extras = it.extras.filterNot { e -> e.id == id }) }
    }

    fun addDoorWindowEntry(
        title: String,
        unitType: DoorWindowUnitType,
        length: Double,
        height: Double,
        quantity: Double,
        rate: Double
    ) {
        if (length <= 0.0 || quantity <= 0.0 || (unitType == DoorWindowUnitType.SQFT && height <= 0.0)) {
            _toastMessage.value = if (_lang.value == AppLang.HI) {
                "कृपया सही लंबाई, ऊंचाई और मात्रा (Qty) डालें"
            } else {
                "Enter valid length, height, and quantity"
            }
            return
        }
        val label = title.trim().ifBlank {
            if (unitType == DoorWindowUnitType.SQFT) {
                "Door/Window ${ _calcState.value.doorWindowEntries.size + 1 } (Sq. Ft.)"
            } else {
                "Door/Window ${ _calcState.value.doorWindowEntries.size + 1 } (Rft.)"
            }
        }
        _calcState.update {
            it.copy(
                doorWindowEntries = it.doorWindowEntries + DoorWindowEntry(
                    title = label,
                    unitType = unitType,
                    length = length,
                    height = if (unitType == DoorWindowUnitType.SQFT) height else 0.0,
                    quantity = quantity,
                    rate = rate.coerceAtLeast(0.0)
                )
            )
        }
    }

    fun updateDoorWindowEntry(updated: DoorWindowEntry) {
        if (updated.length <= 0.0 || updated.quantity <= 0.0 ||
            (updated.unitType == DoorWindowUnitType.SQFT && updated.height <= 0.0)
        ) {
            _toastMessage.value = if (_lang.value == AppLang.HI) {
                "कृपया सही नाप और मात्रा डालें"
            } else {
                "Enter valid dimensions and quantity"
            }
            return
        }
        _calcState.update { state ->
            state.copy(
                doorWindowEntries = state.doorWindowEntries.map { entry ->
                    if (entry.id == updated.id) {
                        updated.copy(
                            height = if (updated.unitType == DoorWindowUnitType.SQFT) updated.height else 0.0,
                            rate = updated.rate.coerceAtLeast(0.0)
                        )
                    } else {
                        entry
                    }
                }
            )
        }
    }

    fun removeDoorWindowEntry(id: Long) {
        _calcState.update { it.copy(doorWindowEntries = it.doorWindowEntries.filterNot { d -> d.id == id }) }
    }

    fun prepareBillFromCalculator(): Boolean {
        val cs = _calcState.value
        val list = mutableListOf<BillLineItem>()
        if (cs.netSqft > 0.0) {
            val names = cs.areas.joinToString(", ") { it.name }.take(60)
            val effectiveRate = if (cs.netSqft > 0.0) cs.tileLaborCost / cs.netSqft else cs.tileRatePerSqft
            list.add(
                BillLineItem(
                    description = "Tile Work ($names)",
                    qty = String.format(Locale.US, "%.2f", cs.netSqft).toDouble(),
                    unit = "sqft",
                    rate = String.format(Locale.US, "%.2f", effectiveRate).toDouble(),
                    amount = cs.tileLaborCost.roundToLong().toDouble()
                )
            )
        }
        cs.doorWindowEntries
            .filter { it.unitType == DoorWindowUnitType.RFT }
            .forEach { entry ->
                list.add(
                    BillLineItem(
                        description = entry.title,
                        qty = String.format(Locale.US, "%.2f", entry.totalMeasurement).toDouble(),
                        unit = "rft",
                        rate = entry.rate,
                        amount = entry.totalAmount.roundToLong().toDouble()
                    )
                )
            }
        cs.extras.forEach { ex ->
            list.add(
                BillLineItem(
                    description = ex.title,
                    qty = ex.qty,
                    unit = ex.unit,
                    rate = ex.rate,
                    amount = ex.amount.roundToLong().toDouble()
                )
            )
        }
        if (list.isEmpty()) {
            _toastMessage.value = if (_lang.value == AppLang.HI) "पहले नाप या एक्स्ट्रा काम जोड़ें" else "Add an area or extra work first"
            return false
        }
        _pendingBillItems.value = list
        return true
    }

    fun prepareBillForCustomer(customerId: Long) {
        _preselectedCustomerId.value = customerId
    }

    fun consumePendingBillData(): Pair<List<BillLineItem>?, Long?> {
        val items = _pendingBillItems.value
        val custId = _preselectedCustomerId.value
        _pendingBillItems.value = null
        _preselectedCustomerId.value = null
        return items to custId
    }

    // --- Bills ---
    fun createBill(
        customerId: Long?,
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        workDate: String,
        discount: Double,
        paidAmount: Double,
        notes: String,
        items: List<BillLineItem>
    ) {
        val uid = _currentUserId.value ?: return
        val cleanItems = items.filter { it.description.isNotBlank() && it.qty > 0.0 }
        if (customerName.isBlank() || cleanItems.isEmpty()) {
            _toastMessage.value = if (_lang.value == AppLang.HI) "ग्राहक और काम का विवरण डालें" else "Customer & items required"
            return
        }
        val subtotal = cleanItems.sumOf { it.amount }
        val disc = discount.coerceAtLeast(0.0)
        val total = (subtotal - disc).coerceAtLeast(0.0)
        val paid = paidAmount.coerceAtLeast(0.0)
        val status = when {
            paid >= total && total > 0.0 -> "paid"
            paid > 0.0 -> "partial"
            else -> "unpaid"
        }
        val billNo = "TM-${(System.currentTimeMillis() % 1000000).toString().padStart(6, '0')}"
        val dateStr = workDate.ifBlank {
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }
        viewModelScope.launch {
            repository.insertBill(
                BillEntity(
                    masonId = uid,
                    customerId = customerId,
                    customerName = customerName.trim(),
                    customerPhone = TileMistriRepository.cleanPhone(customerPhone),
                    customerAddress = customerAddress.trim(),
                    billNumber = billNo,
                    workDate = dateStr,
                    itemsJson = BillLineItem.listToJson(cleanItems),
                    subtotal = subtotal,
                    discount = disc,
                    totalAmount = total,
                    paidAmount = paid,
                    status = status,
                    notes = notes.trim()
                )
            )
            _toastMessage.value = if (_lang.value == AppLang.HI) "बिल सेव हो गया!" else "Bill saved!"
        }
    }

    fun updateBillPayment(bill: BillEntity, newPaidAmount: Double, newNotes: String) {
        val paid = newPaidAmount.coerceAtLeast(0.0)
        val status = when {
            paid >= bill.totalAmount && bill.totalAmount > 0.0 -> "paid"
            paid > 0.0 -> "partial"
            else -> "unpaid"
        }
        viewModelScope.launch {
            repository.updateBill(bill.copy(paidAmount = paid, status = status, notes = newNotes.trim()))
            _toastMessage.value = if (_lang.value == AppLang.HI) "पेमेंट अपडेट हो गया" else "Payment updated"
        }
    }

    fun deleteBill(id: Long) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch { repository.deleteBill(id, uid) }
    }

    // --- Gallery ---
    fun uploadGalleryPhoto(uri: Uri, category: String, caption: String, isPublic: Boolean) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            val savedPath = ImageStorageHelper.savePickedImage(getApplication(), uri, maxDimension = 1080)
            if (savedPath == null) {
                _toastMessage.value = if (_lang.value == AppLang.HI) "फोटो सेव नहीं हो सकी" else "Failed to save photo"
                return@launch
            }
            repository.addPhoto(
                GalleryPhotoEntity(
                    masonId = uid,
                    photoPath = savedPath,
                    caption = caption.trim().take(120),
                    category = category,
                    isPublic = isPublic
                )
            )
            _toastMessage.value = if (_lang.value == AppLang.HI) "फोटो गैलरी में जुड़ गई!" else "Photo added to gallery!"
        }
    }

    fun togglePhotoPublic(photo: GalleryPhotoEntity) {
        viewModelScope.launch {
            repository.updatePhoto(photo.copy(isPublic = !photo.isPublic))
        }
    }

    fun deleteGalleryPhoto(photo: GalleryPhotoEntity) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            ImageStorageHelper.deleteImageFile(photo.photoPath)
            repository.deletePhoto(photo.id, uid)
        }
    }

    // --- Enquiries ---
    fun updateEnquiryStatus(enquiry: EnquiryEntity, newStatus: String) {
        viewModelScope.launch {
            repository.updateEnquiry(enquiry.copy(status = newStatus))
            _toastMessage.value = if (_lang.value == AppLang.HI) "स्टेटस अपडेट हो गया" else "Status updated"
        }
    }

    fun convertEnquiryToCustomer(enquiry: EnquiryEntity) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch {
            repository.saveCustomer(
                CustomerEntity(
                    masonId = uid,
                    name = enquiry.customerName,
                    phone = enquiry.customerPhone,
                    address = enquiry.location,
                    notes = "${enquiry.workType} ${enquiry.approxArea}".trim()
                )
            )
            _toastMessage.value = if (_lang.value == AppLang.HI) "ग्राहक रिकॉर्ड में जुड़ गया!" else "Added to Customer Records!"
        }
    }

    fun deleteEnquiry(id: Long) {
        val uid = _currentUserId.value ?: return
        viewModelScope.launch { repository.deleteEnquiry(id, uid) }
    }

    // --- Admin Controls ---
    fun saveAdminSettings(
        appName: String,
        supportPhone: String,
        announcement: String,
        freeLaunchMode: Boolean,
        subscriptionsEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.saveAppSettings(
                AppSettingsEntity(
                    id = 1,
                    appName = appName.trim().ifBlank { "Tile Mistri" },
                    supportPhone = supportPhone.trim(),
                    announcement = announcement.trim(),
                    freeLaunchMode = freeLaunchMode,
                    subscriptionsEnabled = subscriptionsEnabled
                )
            )
            _toastMessage.value = if (_lang.value == AppLang.HI) "ऐप सेटिंग्स सेव हो गईं" else "App settings saved"
        }
    }

    fun toggleMasonActive(user: UserEntity) {
        viewModelScope.launch { repository.adminUpdateMason(user.copy(isActive = !user.isActive)) }
    }

    fun toggleMasonVerified(user: UserEntity) {
        viewModelScope.launch { repository.adminUpdateMason(user.copy(isVerified = !user.isVerified)) }
    }

    fun updateSubscriptionPlan(plan: SubscriptionPlanEntity) {
        viewModelScope.launch {
            repository.updatePlan(plan)
            _toastMessage.value = if (_lang.value == AppLang.HI) "प्लान अपडेट हो गया" else "Plan updated"
        }
    }
}
