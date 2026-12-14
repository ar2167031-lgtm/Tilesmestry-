package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

@Entity(
    tableName = "users",
    indices = [
        Index(value = ["phone"], unique = true),
        Index(value = ["slug"], unique = true)
    ]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String = "mason", // "mason" or "admin"
    val slug: String,
    val name: String,
    val phone: String,
    val whatsapp: String = "",
    val city: String = "",
    val experienceYears: Int = 0,
    val bio: String = "",
    val photoPath: String = "",
    val passwordHash: String,
    val isActive: Boolean = true,
    val isVerified: Boolean = false,
    val subscriptionPlan: String = "free",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "work_rates")
data class WorkRateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masonId: Long,
    val title: String,
    val unit: String = "sqft",
    val rate: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masonId: Long,
    val name: String,
    val phone: String,
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class BillLineItem(
    val description: String,
    val qty: Double,
    val unit: String,
    val rate: Double,
    val amount: Double
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("description", description)
        put("qty", qty)
        put("unit", unit)
        put("rate", rate)
        put("amount", amount)
    }

    companion object {
        fun listToJson(items: List<BillLineItem>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(raw: String): List<BillLineItem> {
            return try {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            BillLineItem(
                                description = o.optString("description"),
                                qty = o.optDouble("qty", 0.0),
                                unit = o.optString("unit", "sqft"),
                                rate = o.optDouble("rate", 0.0),
                                amount = o.optDouble("amount", 0.0)
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

@Entity(tableName = "bills")
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masonId: Long,
    val customerId: Long? = null,
    val customerName: String,
    val customerPhone: String = "",
    val customerAddress: String = "",
    val billNumber: String,
    val workDate: String,
    val itemsJson: String,
    val subtotal: Double,
    val discount: Double,
    val totalAmount: Double,
    val paidAmount: Double,
    val status: String, // "paid", "partial", "unpaid"
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "gallery_photos")
data class GalleryPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masonId: Long,
    val photoPath: String,
    val caption: String = "",
    val category: String = "Floor",
    val isPublic: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "enquiries")
data class EnquiryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masonId: Long,
    val customerName: String,
    val customerPhone: String,
    val location: String = "",
    val workType: String = "",
    val approxArea: String = "",
    val message: String = "",
    val status: String = "new", // "new", "contacted", "confirmed", "completed", "cancelled"
    val masonNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val appName: String = "Tile Mistri",
    val supportPhone: String = "",
    val announcement: String = "",
    val freeLaunchMode: Boolean = true,
    val subscriptionsEnabled: Boolean = false
)

@Entity(tableName = "subscription_plans")
data class SubscriptionPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val priceInr: Double,
    val durationDays: Int,
    val features: String,
    val isActive: Boolean
)

/**
 * Strictly public projection for Customer Website / Portal.
 * NEVER includes work rates, bills, customers, or private photos.
 */
data class PublicMasonInfo(
    val id: Long,
    val slug: String,
    val name: String,
    val phone: String,
    val whatsapp: String,
    val city: String,
    val experienceYears: Int,
    val bio: String,
    val photoPath: String,
    val isVerified: Boolean
)
