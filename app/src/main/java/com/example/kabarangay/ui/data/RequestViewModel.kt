package com.example.kabarangay.data

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.kabarangay.remote.FirebaseManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Date

class SharedViewModel : ViewModel() {

    private val _requests = MutableLiveData<List<Request>>(emptyList())
    val requests: LiveData<List<Request>> get() = _requests

    private var requestListener: ListenerRegistration? = null

    init {
        startListeningToRequests()
    }

    fun startListeningToRequests() {
        val currentUser = FirebaseManager.auth.currentUser
        if (currentUser == null) {
            _requests.value = emptyList()
            requestListener?.remove()
            return
        }

        requestListener?.remove()
        // Removed .orderBy("date") to avoid the "Missing Index" error.
        // To re-enable sorting, you must create a Composite Index in Firebase Console.
        requestListener = FirebaseManager.db.collection(FirebaseManager.DOCUMENT_REQUESTS_COLLECTION)
            .whereEqualTo("userId", currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("SharedViewModel", "Firestore Listen failed: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val requestList = snapshot.documents.map { doc ->
                        Request.fromMap(doc.id, doc.data ?: emptyMap())
                    }.sortedByDescending { it.date } // Sort locally instead of on server

                    _requests.value = requestList
                }
            }
    }

    fun addRequest(
        documentType: String,
        firstName: String,
        lastName: String,
        purpose: String,
        address: String,
        contactNumber: String,
        emailAdd: String
    ) {
        val currentUser = FirebaseManager.auth.currentUser ?: return
        val trackingId = "KB-${System.currentTimeMillis().toString().takeLast(6)}"

        val requestMap = mapOf(
            "userId" to currentUser.uid,
            "documentName" to documentType,
            "date" to com.google.firebase.Timestamp(Date()),
            "status" to RequestStatus.PENDING.name,
            "trackingId" to trackingId,
            "firstName" to firstName,
            "lastName" to lastName,
            "purpose" to purpose,
            "address" to address,
            "contactNumber" to contactNumber,
            "emailAdd" to emailAdd
        )

        FirebaseManager.db.collection(FirebaseManager.DOCUMENT_REQUESTS_COLLECTION)
            .add(requestMap)
            .addOnSuccessListener {
                Log.d("SharedViewModel", "Request added successfully")
            }
            .addOnFailureListener { e ->
                Log.w("SharedViewModel", "Error adding request", e)
            }
    }

    override fun onCleared() {
        super.onCleared()
        requestListener?.remove()
    }
}
