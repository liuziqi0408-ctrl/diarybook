package com.liuziqi.a202305100203.diarybook

import androidx.lifecycle.LiveData

class DiaryRepository(private val diaryDao: DiaryDao) {

    val allDiaries: LiveData<List<DiaryEntity>> = diaryDao.getAllDiaries()

    fun searchDiaries(query: String): LiveData<List<DiaryEntity>> {
        return diaryDao.searchDiaries("%$query%")
    }

    suspend fun insert(diary: DiaryEntity) {
        diaryDao.insert(diary)
    }

    suspend fun update(diary: DiaryEntity) {
        diaryDao.update(diary)
    }

    suspend fun delete(diary: DiaryEntity) {
        diaryDao.delete(diary)
    }

    suspend fun deleteById(id: Int) {
        diaryDao.deleteById(id)
    }
}