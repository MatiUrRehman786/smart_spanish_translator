package com.spanish.english.learn.spanish.ui.fragment.conversation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    val chatList: LiveData<List<ChatEntity>>

    init {
        val dao = AppDatabase.getDatabase(application).chatDao()
        repository = ChatRepository(dao)
        chatList = repository.allChats.asLiveData()
    }

    fun insertChat(
        fromText: String,
        toText: String,
        fromIndex: Int,
        toIndex: Int,
        isFrom: Boolean
    ) {
        viewModelScope.launch {
            repository.insertChat(
                ChatEntity(
                    fromText = fromText,
                    toText = toText,
                    fromIndex = fromIndex,
                    toIndex = toIndex,
                    isFrom = isFrom
                )
            )
        }
    }

    fun clearAllChats() {
        viewModelScope.launch {
            repository.clearChats()
        }
    }
}
