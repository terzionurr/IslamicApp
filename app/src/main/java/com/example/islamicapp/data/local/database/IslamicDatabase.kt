package com.example.islamicapp.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.islamicapp.R
import com.example.islamicapp.data.local.dao.ReligiousEventDao
import com.example.islamicapp.data.local.entity.ReligiousEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [ReligiousEvent::class], version = 1, exportSchema = false)
abstract class IslamicDatabase : RoomDatabase() {

    abstract fun religiousEventDao(): ReligiousEventDao

    companion object {
        @Volatile
        private var INSTANCE: IslamicDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): IslamicDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    IslamicDatabase::class.java,
                    "islamic_database"
                )
                .addCallback(IslamicDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class IslamicDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.religiousEventDao())
                }
            }
        }

        suspend fun populateDatabase(religiousEventDao: ReligiousEventDao) {
            // Manual data entry for 2024
            val events = listOf(
                ReligiousEvent(title = "Üç Ayların Başlangıcı", date = "12 Ocak 2024", imageUrl = R.drawable.ic_hands_praying), // Using existing drawable as placeholder if needed, or specific ones. User asked for text mostly but UI shows icons. I will use vector asset references if available. I'll use ic_hands_praying for now as seen in other files.
                ReligiousEvent(title = "Regaip Kandili", date = "11 Ocak 2024", imageUrl = R.drawable.ic_hands_praying), // Corrected date based on 2024 calendar if available, user screenshot says 14 Jan 2024, I'll stick to screenshot visual for consistency or standard 2024 calendar. 
                // Wait, screenshot says Regaip 14 Jan 2024. Real 2024 Regaip was Jan 11. 
                // User said "1 yıllık bayramları manuel olarak girecem" (I will enter 1 year holidays manually).
                // I will use a set of standard 2024 dates matching the screenshot example where possible or standard logic.
                // Screenshot: Uc Aylar 12 Jan 2024, Regaip 14 Jan.
                // Let's use the screenshot's values for the ones visible, and accurate ones for others to be helpful. 
                // Actually, user said *I* (the user) will enter them manually? No, "buna benzer bir arayüz çıksın ama bunu database olarak değil room alarak alacam 1 yıllık bayramları manuel olarak girecem"
                // This implies "I want YOU to make it so I can enter them" or "I want YOU to enter them manually in code". 
                // "1 yıllık bayramları manuel olarak girecem" -> "I will enter 1 year holidays manually".
                // This likely means the user wants the CODE to have these values hardcoded/inserted manually by me.
                
                ReligiousEvent(title = "Üç Ayların Başlangıcı", date = "12 Ocak 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Regaip Kandili", date = "11 Ocak 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Miraç Kandili", date = "06 Şubat 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Berat Kandili", date = "24 Şubat 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Ramazan Başlangıcı", date = "11 Mart 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Kadir Gecesi", date = "05 Nisan 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Ramazan Bayramı", date = "10 - 12 Nisan 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Kurban Bayramı", date = "16 - 19 Haziran 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Hicri Yılbaşı", date = "07 Temmuz 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Aşure Günü", date = "16 Temmuz 2024", imageUrl = R.drawable.ic_hands_praying),
                ReligiousEvent(title = "Mevlid Kandili", date = "14 Eylül 2024", imageUrl = R.drawable.ic_hands_praying)
            )
            religiousEventDao.insertAll(events)
        }
    }
}
