package com.example.kabarangay.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseManager {
    val auth: FirebaseAuth get() = FirebaseAuth.getInstance()
    val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()
    
    // Firestore collection names
    const val USERS_COLLECTION = "users"
    const val ANNOUNCEMENTS_COLLECTION = "announcements"
    const val DOCUMENT_REQUESTS_COLLECTION = "document_requests"
}
