package com.liuziqi.a202305100203.diarybook

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "diaries")

data class DiaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)