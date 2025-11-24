package com.example.uniplanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val groupId = "general" // 👈 grupo único por ahora

    init {
        signInIfNeeded()
        listenMessages()
    }

    private fun signInIfNeeded() {
        if (auth.currentUser == null) {
            auth.signInAnonymously()
        }
    }

    private fun listenMessages() {
        db.collection("groups")
            .document(groupId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val list = snap.documents.mapNotNull { d ->
                        d.toObject(ChatMessage::class.java)?.copy(id = d.id)
                    }
                    _messages.value = list
                }
            }
    }

    fun sendMessage(text: String) {
        val user = auth.currentUser ?: return
        val msg = ChatMessage(
            text = text,
            senderId = user.uid,
            senderName = "Usuario"
        )

        db.collection("groups")
            .document(groupId)
            .collection("messages")
            .add(msg)
    }
}
