package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AppSettingsEntity
import com.example.data.local.BillEntity
import com.example.data.local.CustomerEntity
import com.example.data.local.EnquiryEntity
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.PublicMasonInfo
import com.example.data.local.SubscriptionPlanEntity
import com.example.data.local.UserEntity
import com.example.data.local.WorkRateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom

class TileMistriRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val rateDao = db.rateDao()
    private val customerDao = db.customerDao()
    private val billDao = db.billDao()
    private val galleryDao = db.galleryDao()
    private val enquiryDao = db.enquiryDao()
    private val settingsDao = db.settingsDao()

    suspend fun ensureSeeded() {
        if (settingsDao.getSettingsOnce() == null) {
            settingsDao.upsertSettings(
                AppSettingsEntity(
                    id = 1,
                    appName = "Tile Mistri",
                    supportPhone = "9999999999",
                    announcement = "",
                    freeLaunchMode = true,
                    subscriptionsEnabled = false
                )
            )
        }
        if (settingsDao.countPlans() == 0) {
            settingsDao.insertPlans(
                listOf(
                    SubscriptionPlanEntity(
                        code = "free",
                        name = "Free Launch Plan",
                        priceInr = 0.0,
                        durationDays = 3650,
                        features = "All tools unlocked completely free at launch",
                        isActive = true
                    ),
                    SubscriptionPlanEntity(
                        code = "monthly_pro",
                        name = "Pro Monthly (Future)",
                        priceInr = 99.0,
                        durationDays = 30,
                        features = "Unlimited Bills, Gallery & Public Website",
                        isActive = false
                    ),
                    SubscriptionPlanEntity(
                        code = "yearly_pro",
                        name = "Pro Yearly (Future)",
                        priceInr = 999.0,
                        durationDays = 365,
                        features = "All Pro features for 1 full year",
                        isActive = false
                    )
                )
            )
        }
        if (userDao.countAdmins() == 0) {
            userDao.insert(
                UserEntity(
                    role = "admin",
                    slug = "admin",
                    name = "App Admin",
                    phone = "9999999999",
                    city = "Head Office",
                    passwordHash = hashPassword("admin1234"),
                    isActive = true,
                    isVerified = true
                )
            )
        }
        if (userDao.countMasons() == 0) {
            val demoId = userDao.insert(
                UserEntity(
                    role = "mason",
                    slug = "ramesh-tile-mistri",
                    name = "रमेश कुमार (Ramesh Kumar)",
                    phone = "9876543210",
                    whatsapp = "9876543210",
                    city = "Jaipur",
                    experienceYears = 10,
                    bio = "फर्श टाइल, बाथरूम वॉल टाइल, इटालियन मार्बल और ग्रेनाइट सीढ़ी फिटिंग के अनुभवी कारीगर।",
                    passwordHash = hashPassword("1234"),
                    isActive = true,
                    isVerified = true
                )
            )
            seedDefaultRates(demoId)
        }
    }

    private suspend fun seedDefaultRates(masonId: Long) {
        rateDao.insertAll(
            listOf(
                WorkRateEntity(masonId = masonId, title = "Floor Tile Fitting (फर्श टाइल)", unit = "sqft", rate = 18.0),
                WorkRateEntity(masonId = masonId, title = "Wall / Bathroom Tile (दीवार टाइल)", unit = "sqft", rate = 22.0),
                WorkRateEntity(masonId = masonId, title = "Granite / Marble Fitting (ग्रेनाइट)", unit = "sqft", rate = 45.0),
                WorkRateEntity(masonId = masonId, title = "Tile Skirting (स्कर्टिंग)", unit = "rft", rate = 15.0),
                WorkRateEntity(masonId = masonId, title = "Staircase Granite Step (सीढ़ी)", unit = "piece", rate = 350.0),
                WorkRateEntity(masonId = masonId, title = "Epoxy Grouting (इपॉक्सी)", unit = "sqft", rate = 10.0)
            )
        )
    }

    suspend fun registerMason(name: String, rawPhone: String, city: String, password: String): Result<UserEntity> {
        val phone = cleanPhone(rawPhone)
        if (name.isBlank() || phone.length < 10 || password.length < 4) {
            return Result.failure(IllegalArgumentException("कृपया नाम, 10 अंकों का मोबाइल नंबर और कम से कम 4 अंकों का पासवर्ड डालें।"))
        }
        if (userDao.getByPhone(phone) != null) {
            return Result.failure(IllegalStateException("यह मोबाइल नंबर पहले से रजिस्टर है।"))
        }
        val slug = generateUniqueSlug(name)
        val user = UserEntity(
            role = "mason",
            slug = slug,
            name = name.trim(),
            phone = phone,
            whatsapp = phone,
            city = city.trim(),
            passwordHash = hashPassword(password)
        )
        val id = userDao.insert(user)
        seedDefaultRates(id)
        return Result.success(user.copy(id = id))
    }

    suspend fun login(rawPhone: String, password: String): Result<UserEntity> {
        val phone = cleanPhone(rawPhone)
        val user = userDao.getByPhone(phone)
            ?: return Result.failure(IllegalArgumentException("गलत मोबाइल नंबर या पासवर्ड।"))
        if (!verifyPassword(password, user.passwordHash)) {
            return Result.failure(IllegalArgumentException("गलत मोबाइल नंबर या पासवर्ड।"))
        }
        if (!user.isActive) {
            return Result.failure(IllegalStateException("यह खाता बंद है। एडमिन से संपर्क करें।"))
        }
        return Result.success(user)
    }

    suspend fun getUserById(id: Long): UserEntity? = userDao.getById(id)

    fun observeUser(id: Long): Flow<UserEntity?> = userDao.observeById(id)

    suspend fun updateMasonProfile(
        currentUser: UserEntity,
        name: String,
        rawPhone: String,
        rawWhatsapp: String,
        city: String,
        experienceYears: Int,
        bio: String,
        rawSlug: String,
        photoPath: String,
        newPassword: String
    ): Result<UserEntity> {
        val phone = cleanPhone(rawPhone)
        val whatsapp = cleanPhone(rawWhatsapp).ifBlank { phone }
        if (name.isBlank() || phone.length < 10) {
            return Result.failure(IllegalArgumentException("नाम और 10 अंकों का फोन नंबर जरूरी है।"))
        }
        val phoneOwner = userDao.getByPhone(phone)
        if (phoneOwner != null && phoneOwner.id != currentUser.id) {
            return Result.failure(IllegalStateException("यह फोन नंबर दूसरे खाते में उपयोग हो रहा है।"))
        }
        val cleanedSlug = rawSlug.lowercase().replace(Regex("[^a-z0-9-]+"), "-").trim('-').ifBlank { currentUser.slug }
        val slugOwner = userDao.getBySlug(cleanedSlug)
        if (slugOwner != null && slugOwner.id != currentUser.id) {
            return Result.failure(IllegalStateException("यह वेबसाइट लिंक (Slug) पहले से लिया जा चुका है।"))
        }
        val updatedHash = if (newPassword.length >= 4) hashPassword(newPassword) else currentUser.passwordHash
        val updated = currentUser.copy(
            name = name.trim(),
            phone = phone,
            whatsapp = whatsapp,
            city = city.trim(),
            experienceYears = experienceYears.coerceIn(0, 70),
            bio = bio.trim().take(500),
            slug = cleanedSlug,
            photoPath = photoPath,
            passwordHash = updatedHash
        )
        userDao.update(updated)
        return Result.success(updated)
    }

    // --- Rates ---
    fun observeRates(masonId: Long): Flow<List<WorkRateEntity>> = rateDao.observeRates(masonId)
    suspend fun saveRate(rate: WorkRateEntity) {
        if (rate.id == 0L) rateDao.insert(rate) else rateDao.update(rate)
    }
    suspend fun deleteRate(id: Long, masonId: Long) = rateDao.delete(id, masonId)

    // --- Customers ---
    fun observeCustomers(masonId: Long): Flow<List<CustomerEntity>> = customerDao.observeCustomers(masonId)
    suspend fun saveCustomer(customer: CustomerEntity) {
        val cleaned = customer.copy(phone = cleanPhone(customer.phone))
        if (cleaned.id == 0L) customerDao.insert(cleaned) else customerDao.update(cleaned)
    }
    suspend fun deleteCustomer(id: Long, masonId: Long) = customerDao.delete(id, masonId)

    // --- Bills ---
    fun observeBills(masonId: Long): Flow<List<BillEntity>> = billDao.observeBills(masonId)
    suspend fun insertBill(bill: BillEntity): Long = billDao.insert(bill)
    suspend fun updateBill(bill: BillEntity) = billDao.update(bill)
    suspend fun deleteBill(id: Long, masonId: Long) = billDao.delete(id, masonId)

    // --- Gallery ---
    fun observeGallery(masonId: Long): Flow<List<GalleryPhotoEntity>> = galleryDao.observeGallery(masonId)
    suspend fun addPhoto(photo: GalleryPhotoEntity) = galleryDao.insert(photo)
    suspend fun updatePhoto(photo: GalleryPhotoEntity) = galleryDao.update(photo)
    suspend fun deletePhoto(id: Long, masonId: Long) = galleryDao.delete(id, masonId)

    // --- Enquiries ---
    fun observeEnquiries(masonId: Long): Flow<List<EnquiryEntity>> = enquiryDao.observeEnquiries(masonId)
    suspend fun updateEnquiry(enquiry: EnquiryEntity) = enquiryDao.update(enquiry)
    suspend fun deleteEnquiry(id: Long, masonId: Long) = enquiryDao.delete(id, masonId)

    // --- STRICTLY PUBLIC Customer Profile Queries (never exposes rates, bills, or private records) ---
    fun observePublicMasonBySlug(slug: String): Flow<PublicMasonInfo?> = userDao.observePublicMasonBySlug(slug)
    fun observePublicMasonDirectory(): Flow<List<PublicMasonInfo>> = userDao.observePublicMasonDirectory()
    fun observePublicGallery(masonId: Long): Flow<List<GalleryPhotoEntity>> = galleryDao.observePublicGallery(masonId)
    suspend fun getPublicGalleryOnce(masonId: Long): List<GalleryPhotoEntity> = galleryDao.getPublicGalleryOnce(masonId)

    suspend fun getDefaultPublicSlug(): String? = userDao.getFirstActiveMason()?.slug

    suspend fun submitCustomerEnquiry(
        masonId: Long,
        customerName: String,
        customerPhone: String,
        location: String,
        workType: String,
        approxArea: String,
        message: String
    ): Result<Unit> {
        val phone = cleanPhone(customerPhone)
        if (customerName.isBlank() || phone.length < 10) {
            return Result.failure(IllegalArgumentException("कृपया नाम और 10 अंकों का मोबाइल नंबर लिखें।"))
        }
        enquiryDao.insert(
            EnquiryEntity(
                masonId = masonId,
                customerName = customerName.trim().take(80),
                customerPhone = phone,
                location = location.trim().take(120),
                workType = workType.trim().take(80),
                approxArea = approxArea.trim().take(50),
                message = message.trim().take(500)
            )
        )
        return Result.success(Unit)
    }

    // --- App Settings & Admin ---
    fun observeAppSettings(): Flow<AppSettingsEntity> = settingsDao.observeSettings().map {
        it ?: AppSettingsEntity()
    }
    fun observePlans(): Flow<List<SubscriptionPlanEntity>> = settingsDao.observePlans()
    fun observeAllMasons(): Flow<List<UserEntity>> = userDao.observeAllMasons()
    fun observeTotalBillCount(): Flow<Int> = billDao.observeTotalBillCount()
    fun observeTotalCustomerCount(): Flow<Int> = customerDao.observeTotalCustomerCount()
    fun observeTotalEnquiryCount(): Flow<Int> = enquiryDao.observeTotalEnquiryCount()

    suspend fun saveAppSettings(settings: AppSettingsEntity) = settingsDao.upsertSettings(settings)
    suspend fun updatePlan(plan: SubscriptionPlanEntity) = settingsDao.updatePlan(plan)
    suspend fun adminUpdateMason(user: UserEntity) = userDao.update(user)

    private suspend fun generateUniqueSlug(name: String): String {
        val base = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifBlank { "mistri" }
        var candidate = base
        var idx = 1
        while (userDao.getBySlug(candidate) != null) {
            candidate = "$base-$idx"
            idx++
        }
        return candidate
    }

    companion object {
        fun cleanPhone(raw: String): String = raw.filter { it.isDigit() }.takeLast(10)

        fun hashPassword(password: String): String {
            val saltBytes = ByteArray(16)
            SecureRandom().nextBytes(saltBytes)
            val salt = saltBytes.joinToString("") { "%02x".format(it) }
            val digest = sha256("$salt:$password")
            return "$salt:$digest"
        }

        fun verifyPassword(password: String, stored: String): Boolean {
            val parts = stored.split(":")
            if (parts.size != 2) return false
            val expected = sha256("${parts[0]}:$password")
            return MessageDigest.isEqual(expected.toByteArray(), parts[1].toByteArray())
        }

        private fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
