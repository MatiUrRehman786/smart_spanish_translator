package com.spanish.english.learn.spanish.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.spanish.english.learn.spanish.databinding.ItemLanguageBinding
import com.spanish.english.learn.spanish.model.TranslatorLanguage

class LanguageAdapter(
    private val language: String,
    private val originalList: List<TranslatorLanguage>,
    private val click: (TranslatorLanguage) -> Unit
) : RecyclerView.Adapter<LanguageAdapter.Holder>() {

    private var filteredList = ArrayList(originalList)

    class Holder(val binding: ItemLanguageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = Holder(
        ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val data = filteredList[position]

        if(data.langName==language){
            holder.binding.langRB.isChecked=true
        }else{

            holder.binding.langRB.isChecked=false
        }
        holder.binding.title.text = data.langName
        holder.binding.flag.setImageResource(data.langFlag)
        holder.binding.langLL.setOnClickListener { click(data) }
    }

    override fun getItemCount() = filteredList.size

    fun filter(text: String) {
        val query = text.lowercase()
        filteredList = ArrayList(
            originalList.filter {
                it.langName.lowercase().contains(query)
            }
        )
        notifyDataSetChanged()
    }
}

