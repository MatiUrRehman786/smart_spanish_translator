package com.spanish.english.learn.spanish.ui.fragment.conversation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spanish.english.learn.spanish.databinding.ItemDesignChatLeftBinding
import com.spanish.english.learn.spanish.databinding.ItemDesignChatRightBinding
import com.spanish.english.learn.spanish.utils.AppLanguages

//class ChatAdapter : RecyclerView.Adapter<ChatAdapter.ChatVH>() {
//
//    private val chatList = mutableListOf<ChatEntity>()
//
//    class ChatVH(val binding: ItemDesignChatRightBinding) :
//        RecyclerView.ViewHolder(binding.root)
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatVH {
//        val binding = ItemDesignChatRightBinding.inflate(
//            LayoutInflater.from(parent.context),
//            parent,
//            false
//        )
//        return ChatVH(binding)
//    }
//
//    override fun onBindViewHolder(holder: ChatVH, position: Int) {
//        val item = chatList[position]
//        holder.binding.fromTV.text = item.fromText
//        holder.binding.toTV.text = item.toText
//    }
//
//    override fun getItemCount(): Int = chatList.size
//
//    fun submitList(list: List<ChatEntity>) {
//        chatList.clear()
//        chatList.addAll(list)
//        notifyDataSetChanged()
//    }
//}

class ChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val chatList = mutableListOf<ChatEntity>()

    companion object {
        private const val VIEW_RIGHT = 1
        private const val VIEW_LEFT = 2
    }


    class RightVH(val binding: ItemDesignChatRightBinding) :
        RecyclerView.ViewHolder(binding.root)

    class LeftVH(val binding: ItemDesignChatLeftBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun getItemViewType(position: Int): Int {
        return if (chatList[position].isFrom) VIEW_RIGHT else VIEW_LEFT
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_RIGHT -> {
                val binding = ItemDesignChatRightBinding.inflate(inflater, parent, false)
                RightVH(binding)
            }
            else -> {
                val binding = ItemDesignChatLeftBinding.inflate(inflater, parent, false)
                LeftVH(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = chatList[position]

        when (holder) {
            is RightVH -> {
                holder.binding.fromTV.text = item.fromText
                holder.binding.toTV.text = item.toText
                holder.binding.fromTitleTV.text = AppLanguages.langNamesForSimple[item.fromIndex].langName
                holder.binding.toTitleTV.text = AppLanguages.langNamesForSimple[item.toIndex].langName
            }

            is LeftVH -> {
                holder.binding.fromTV.text = item.fromText
                holder.binding.toTV.text = item.toText
                holder.binding.fromTitleTV.text = AppLanguages.langNamesForSimple[item.fromIndex].langName
                holder.binding.toTitleTV.text = AppLanguages.langNamesForSimple[item.toIndex].langName
            }
        }
    }

    override fun getItemCount(): Int = chatList.size

    fun submitList(list: List<ChatEntity>) {
        chatList.clear()
        chatList.addAll(list)
        notifyDataSetChanged()
    }
}

