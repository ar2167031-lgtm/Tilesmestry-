package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        WorkRateEntity::class,
        CustomerEntity::class,
        BillEntity::class,
        GalleryPhotoEntity::class,
        EnquiryEntity::class,
        AppSettingsEntity::class,
        SubscriptionPlanEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun rateDao(): RateDao
    abstract fun customerDao(): CustomerDao
    abstract fun billDao(): BillDao
    abstract fun galleryDao(): GalleryDao
    abstract fun enquiryDao(): EnquiryDao
    abstract fun settingsDao(): SettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tile_mistri.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
