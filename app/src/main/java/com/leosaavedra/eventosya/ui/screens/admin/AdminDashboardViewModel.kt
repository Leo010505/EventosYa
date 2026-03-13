package com.leosaavedra.eventosya.ui.screens.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import java.text.SimpleDateFormat
import java.util.*

data class ScanLog(
    val id: String = "",
    val staffName: String = "",
    val timestamp: Timestamp? = null,
    val ticketId: String = ""
) {
    val formattedTime: String
        get() {
            val date = timestamp?.toDate() ?: Date()
            return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(date)
        }
}

class AdminDashboardViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    var recentScans by mutableStateOf<List<ScanLog>>(emptyList())
        private set

    var isLoadingLogs by mutableStateOf(true)
        private set

    init {
        observeRecentScans()
    }

    private fun observeRecentScans() {
        db.collection("scan_logs")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(5)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    isLoadingLogs = false
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    recentScans = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(ScanLog::class.java)?.copy(id = doc.id)
                    }
                }
                isLoadingLogs = false
            }
    }
}
