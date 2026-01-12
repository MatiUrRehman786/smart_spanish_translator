package com.spanish.english.learn.spanish.ui.fragment.conversation

import kotlinx.coroutines.flow.Flow

class ChatRepository(private val chatDao: ChatDao) {

    val allChats: Flow<List<ChatEntity>> = chatDao.getAllChats()

    suspend fun insertChat(chat: ChatEntity) {
        chatDao.insertChat(chat)
    }

    suspend fun clearChats() {
        chatDao.clearChats()
    }
}
