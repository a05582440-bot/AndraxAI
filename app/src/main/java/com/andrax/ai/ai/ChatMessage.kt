package com.andrax.ai.ai

import kotlinx.serialization.Serializable
import java.util.*

@Serializable
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: Role = Role.USER,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val commandOutput: String? = null,
    val modelUsed: String? = null
) {
    enum class Role {
        USER, ASSISTANT, SYSTEM, TOOL
    }

    companion object {
        fun system(content: String) = ChatMessage(role = Role.SYSTEM, content = content)
        fun user(content: String) = ChatMessage(role = Role.USER, content = content)
        fun assistant(content: String) = ChatMessage(role = Role.ASSISTANT, content = content)
        fun tool(content: String, toolName: String) = ChatMessage(role = Role.TOOL, content = content).copy(modelUsed = toolName)
    }
}