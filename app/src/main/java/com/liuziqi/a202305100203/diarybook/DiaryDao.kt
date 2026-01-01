package com.liuziqi.a202305100203.diarybook

import androidx.lifecycle.LiveData
import androidx.room.*
import java.util.Date

@Dao
interface DiaryDao {

    @Query("SELECT * FROM diaries ORDER BY updatedAt DESC")
    fun getAllDiaries(): LiveData<List<DiaryEntity>>

    @Query("SELECT * FROM diaries WHERE title LIKE :query OR content LIKE :query ORDER BY updatedAt DESC")
    fun searchDiaries(query: String): LiveData<List<DiaryEntity>>

    @Insert
    suspend fun insert(diary: DiaryEntity)

    @Update
    suspend fun update(diary: DiaryEntity)

    @Delete
    suspend fun delete(diary: DiaryEntity)

    @Query("DELETE FROM diaries WHERE id = :id")
    suspend fun deleteById(id: Int)
}