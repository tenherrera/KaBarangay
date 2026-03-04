package com.example.kabarangay.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.kabarangay.R
import com.example.kabarangay.room.KabarangayDatabase
import com.example.kabarangay.room.officials.OfficialsDAO
import com.example.kabarangay.room.officials.OfficialsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OfficialsViewModel(application: Application) : AndroidViewModel(application) {

    private val database = KabarangayDatabase.getDatabase(application)
    private val officialsDao = database.officialsDao()

    // LiveData that is exposed to the UI
    val allOfficials: LiveData<List<OfficialsEntity>> = officialsDao.getAllOfficials()

    init {
        checkAndPopulate()
    }

    private fun checkAndPopulate() {
        viewModelScope.launch(Dispatchers.IO) {
            val count = officialsDao.getCount()
            if (count == 0) {
                prePopulate()
            }
        }
    }

    private suspend fun prePopulate() {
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

    fun insert(official: OfficialsEntity) = viewModelScope.launch {
        officialsDao.insertOfficial(official)
    }

    fun update(official: OfficialsEntity) = viewModelScope.launch {
        officialsDao.updateOfficial(official)
    }

    fun delete(official: OfficialsEntity) = viewModelScope.launch {
        officialsDao.deleteOfficial(official)
    }
}
