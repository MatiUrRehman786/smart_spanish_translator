package com.spanish.english.learn.spanish.ui.fragment.conversation

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChat(chat: ChatEntity)

    @Query("SELECT * FROM chat_table ORDER BY id ASC")
    fun getAllChats(): Flow<List<ChatEntity>>

    @Query("DELETE FROM chat_table")
    suspend fun clearChats()
}
