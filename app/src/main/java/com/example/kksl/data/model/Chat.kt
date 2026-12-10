package com.example.kksl.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ChatSender { USER, ASSISTANT }

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: ChatSender,
    val text: String,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
    val actionType: String? = null,
    val actionAmount: Double? = null,
    val actionTarget: String? = null,
    val billsAlloc: Double = 0.0,
    val vaultAlloc: Double = 0.0,
    var isAuthorized: Boolean = false
)
