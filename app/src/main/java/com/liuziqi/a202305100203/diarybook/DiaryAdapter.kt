package com.liuziqi.a202305100203.diarybook

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.*

class DiaryAdapter(
    private var diaries: List<DiaryEntity> = emptyList(),
    private val onItemClick: (DiaryEntity) -> Unit,
    private val onItemDelete: (DiaryEntity) -> Unit
) : RecyclerView.Adapter<DiaryAdapter.DiaryViewHolder>() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    inner class DiaryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvTitle)
        private val tvContent: TextView = itemView.findViewById(R.id.tvContent)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardView)

        fun bind(diary: DiaryEntity) {
            tvTitle.text = diary.title
            tvContent.text = diary.content
            tvDate.text = dateFormat.format(diary.updatedAt)

            itemView.setOnClickListener {
                onItemClick(diary)
            }

            // 添加左滑删除功能
            itemView.setOnLongClickListener {
                onItemDelete(diary)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiaryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_diary, parent, false)
        return DiaryViewHolder(view)
    }

    override fun onBindViewHolder(holder: DiaryViewHolder, position: Int) {
        holder.bind(diaries[position])
    }

    override fun getItemCount(): Int = diaries.size

    fun updateData(newDiaries: List<DiaryEntity>) {
        diaries = newDiaries
        notifyDataSetChanged()
    }
}