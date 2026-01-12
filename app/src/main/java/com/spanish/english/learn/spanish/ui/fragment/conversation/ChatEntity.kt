package com.spanish.english.learn.spanish.ui.fragment.conversation

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_table")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fromText: String,
    val toText: String,
    val fromIndex: Int,
    val toIndex: Int,
    val isFrom: Boolean
)