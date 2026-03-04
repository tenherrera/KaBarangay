package com.example.kabarangay.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.kabarangay.R
import com.example.kabarangay.room.officials.OfficialsDAO
import com.example.kabarangay.room.user.UserDAO
import com.example.kabarangay.room.user.UserEntity
import com.example.kabarangay.room.officials.OfficialsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.mindrot.jbcrypt.BCrypt

@Database(
    entities = [UserEntity::class, OfficialsEntity::class],
    version = 7, // Increment for imageResId support
    exportSchema = true
)
abstract class KabarangayDatabase: RoomDatabase() {

    abstract fun userDao(): UserDAO
    abstract fun officialsDao(): OfficialsDAO


    companion object {
        @Volatile
        private var INSTANCE: KabarangayDatabase? = null

        fun getDatabase(context: Context): KabarangayDatabase{
            return INSTANCE?: synchronized(this)
            {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    klass = KabarangayDatabase::class.java,
                    name= "kabarangay_db"
                )
                    .addCallback(DatabaseCallback(context))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prePopulateUsers(database.userDao())
                    prePopulateOfficials(database.officialsDao())
                }
            }
        }

        suspend fun prePopulateUsers(userDao: UserDAO) {
            val hashedAdminPassword1 = BCrypt.hashpw("Adminpassword1", BCrypt.gensalt())
            val admin1 = UserEntity(
                fullName = "Admin Alex",
                emailAddress = "admin.alex@example.com",
                mobileNumber = "09000000001",
                password = hashedAdminPassword1,
                role = "ADMIN"
            )
            userDao.insertUser(admin1)
        }

        suspend fun prePopulateOfficials(officialsDao: OfficialsDAO) {
            val defaultOfficials = listOf(
                OfficialsEntity(
                    name = "Hon. Juan Dela Cruz",
                    position = "Barangay Captain",
                    contact = "(02) 8837-0000",
                    email = "punongbarangay@signal.gov.ph",
                    address = "Barangay Hall, Signal Village",
                    responsibilities = "Overall head of the barangay governance.",
                    photoUri = null,
                    imageResId = R.drawable.img_captain
                ),
                OfficialsEntity(
                    name = "Hon. Maria Santos",
                    position = "Barangay Kagawad",
                    contact = "0912-345-6789",
                    email = "m.santos@signal.gov.ph",
                    address = "Purok 1, Signal Village",
                    responsibilities = "Chairperson: Committee on Health and Sanitation.",
                    photoUri = null,
                    imageResId = R.drawable.img_kagawad1
                ),
                OfficialsEntity(
                    name = "Hon. Roberto Gomez",
                    position = "Barangay Kagawad",
                    contact = "0917-888-9999",
                    email = "r.gomez@signal.gov.ph",
                    address = "Purok 2, Signal Village",
                    responsibilities = "Chairperson: Committee on Peace and Order.",
                    photoUri = null,
                    imageResId = R.drawable.img_kagawad2
                ),
                OfficialsEntity(
                    name = "Hon. Elena Reyes",
                    position = "Barangay Kagawad",
                    contact = "0920-111-2222",
                    email = "e.reyes@signal.gov.ph",
                    address = "Purok 3, Signal Village",
                    responsibilities = "Chairperson: Committee on Education.",
                    photoUri = null,
                    imageResId = R.drawable.img_kagawad3
                ),
                OfficialsEntity(
                    name = "Hon. Antonio Luna",
                    position = "Barangay Kagawad",
                    contact = "0915-333-4444",
                    email = "a.luna@signal.gov.ph",
                    address = "Purok 4, Signal Village",
                    responsibilities = "Chairperson: Committee on Infrastructure.",
                    photoUri = null,
                    imageResId = R.drawable.img_kagawad4
                ),
                OfficialsEntity(
                    name = "Hon. Ricardo Dalisay",
                    position = "Barangay Kagawad",
                    contact = "0919-777-8888",
                    email = "r.dalisay@signal.gov.ph",
                    address = "Purok 5, Signal Village",
                    responsibilities = "Chairperson: Committee on Agriculture.",
                    photoUri = null,
                    imageResId = R.drawable.img_kagawad5
                ),
                OfficialsEntity(
                    name = "Hon. Sylvia Lim",
                    position = "Barangay Secretary",
                    contact = "0918-555-6666",
                    email = "secretary@signal.gov.ph",
                    address = "Barangay Hall, Signal Village",
                    responsibilities = "Handles all barangay records and documentation.",
                    photoUri = null,
                    imageResId = R.drawable.img_kagawad6
                )
            )
            for (official in defaultOfficials) {
                officialsDao.insertOfficial(official)
            }
        }
    }
}
