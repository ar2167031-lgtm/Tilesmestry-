package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE slug = :slug LIMIT 1")
    suspend fun getBySlug(slug: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'mason' ORDER BY id DESC")
    fun observeAllMasons(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
    suspend fun countAdmins(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = 'mason'")
    suspend fun countMasons(): Int

    @Query("SELECT * FROM users WHERE role = 'mason' AND isActive = 1 ORDER BY id ASC LIMIT 1")
    suspend fun getFirstActiveMason(): UserEntity?

    @Query(
        "SELECT id, slug, name, phone, whatsapp, city, experienceYears, bio, photoPath, isVerified " +
            "FROM users WHERE slug = :slug AND role = 'mason' AND isActive = 1 LIMIT 1"
    )
    fun observePublicMasonBySlug(slug: String): Flow<PublicMasonInfo?>

    @Query(
        "SELECT id, slug, name, phone, whatsapp, city, experienceYears, bio, photoPath, isVerified " +
            "FROM users WHERE role = 'mason' AND isActive = 1 ORDER BY isVerified DESC, id ASC"
    )
    fun observePublicMasonDirectory(): Flow<List<PublicMasonInfo>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface RateDao {
    @Query("SELECT * FROM work_rates WHERE masonId = :masonId ORDER BY id ASC")
    fun observeRates(masonId: Long): Flow<List<WorkRateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(rate: WorkRateEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: List<WorkRateEntity>)

    @Update
    suspend fun update(rate: WorkRateEntity)

    @Query("DELETE FROM work_rates WHERE id = :id AND masonId = :masonId")
    suspend fun delete(id: Long, masonId: Long)
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE masonId = :masonId ORDER BY id DESC")
    fun observeCustomers(masonId: Long): Flow<List<CustomerEntity>>

    @Query("SELECT COUNT(*) FROM customers")
    fun observeTotalCustomerCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity): Long

    @Update
    suspend fun update(customer: CustomerEntity)

    @Query("DELETE FROM customers WHERE id = :id AND masonId = :masonId")
    suspend fun delete(id: Long, masonId: Long)
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE masonId = :masonId ORDER BY id DESC")
    fun observeBills(masonId: Long): Flow<List<BillEntity>>

    @Query("SELECT COUNT(*) FROM bills")
    fun observeTotalBillCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bill: BillEntity): Long

    @Update
    suspend fun update(bill: BillEntity)

    @Query("DELETE FROM bills WHERE id = :id AND masonId = :masonId")
    suspend fun delete(id: Long, masonId: Long)
}

@Dao
interface GalleryDao {
    @Query("SELECT * FROM gallery_photos WHERE masonId = :masonId ORDER BY id DESC")
    fun observeGallery(masonId: Long): Flow<List<GalleryPhotoEntity>>

    @Query("SELECT * FROM gallery_photos WHERE masonId = :masonId AND isPublic = 1 ORDER BY id DESC")
    fun observePublicGallery(masonId: Long): Flow<List<GalleryPhotoEntity>>

    @Query("SELECT * FROM gallery_photos WHERE masonId = :masonId AND isPublic = 1 ORDER BY id DESC")
    suspend fun getPublicGalleryOnce(masonId: Long): List<GalleryPhotoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(photo: GalleryPhotoEntity): Long

    @Update
    suspend fun update(photo: GalleryPhotoEntity)

    @Query("DELETE FROM gallery_photos WHERE id = :id AND masonId = :masonId")
    suspend fun delete(id: Long, masonId: Long)
}

@Dao
interface EnquiryDao {
    @Query("SELECT * FROM enquiries WHERE masonId = :masonId ORDER BY id DESC")
    fun observeEnquiries(masonId: Long): Flow<List<EnquiryEntity>>

    @Query("SELECT COUNT(*) FROM enquiries")
    fun observeTotalEnquiryCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(enquiry: EnquiryEntity): Long

    @Update
    suspend fun update(enquiry: EnquiryEntity)

    @Query("DELETE FROM enquiries WHERE id = :id AND masonId = :masonId")
    suspend fun delete(id: Long, masonId: Long)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Query("SELECT * FROM subscription_plans ORDER BY id ASC")
    fun observePlans(): Flow<List<SubscriptionPlanEntity>>

    @Query("SELECT COUNT(*) FROM subscription_plans")
    suspend fun countPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlans(plans: List<SubscriptionPlanEntity>)

    @Update
    suspend fun updatePlan(plan: SubscriptionPlanEntity)
}
