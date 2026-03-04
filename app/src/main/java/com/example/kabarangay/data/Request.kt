package com.example.kabarangay.data

import com.google.firebase.Timestamp
import java.util.Date

enum class RequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
    COMPLETED
}

data class Request(
    val id: String = "", // Firestore Document ID
    val userId: String = "", // ID of the user who made the request
    val documentName: String = "",
    val date: Date = Date(),
    val status: RequestStatus = RequestStatus.PENDING,
    val trackingId: String = "",
    val reason: String? = null,
    val note: String? = null,
    val firstName: String = "",
    val lastName: String = "",
    val purpose: String = "",
    val address: String = "",
    val contactNumber: String = "",
    val emailAdd: String = ""
) {
    // Helper to convert Firestore Map to Request object
    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): Request {
            return Request(
                id = id,
                userId = map["userId"] as? String ?: "",
                documentName = map["documentName"] as? String ?: "",
                date = (map["date"] as? Timestamp)?.toDate() ?: Date(),
                status = RequestStatus.valueOf(map["status"] as? String ?: "PENDING"),
                trackingId = map["trackingId"] as? String ?: "",
                reason = map["reason"] as? String,
                note = map["note"] as? String,
                firstName = map["firstName"] as? String ?: "",
                lastName = map["lastName"] as? String ?: "",
                purpose = map["purpose"] as? String ?: "",
                address = map["address"] as? String ?: "",
                contactNumber = map["contactNumber"] as? String ?: "",
                emailAdd = map["emailAdd"] as? String ?: ""
            )
        }

        fun Request.toMap(): Map<String, Any?> {
            return mapOf(
                "userId" to userId,
                "documentName" to documentName,
                "date" to Timestamp(date),
                "status" to status.name,
                "trackingId" to trackingId,
                "reason" to reason,
                "note" to note,
                "firstName" to firstName,
                "lastName" to lastName,
                "purpose" to purpose,
                "address" to address,
                "contactNumber" to contactNumber,
                "emailAdd" to emailAdd
            )
        }
    }
}
