package com.liuziqi.a202305100203.diarybook.viewmodel

import androidx.lifecycle.*
import com.liuziqi.a202305100203.diarybook.DiaryEntity
import com.liuziqi.a202305100203.diarybook.DiaryRepository
import kotlinx.coroutines.launch

class DiaryViewModel(private val repository: DiaryRepository) : ViewModel() {

    private val _searchQuery = MutableLiveData<String>("")
    private val _allDiaries = repository.allDiaries

    val diaries: LiveData<List<DiaryEntity>> = MediatorLiveData<List<DiaryEntity>>().apply {
        addSource(_searchQuery) { query ->
            if (query.isNullOrBlank()) {
                value = _allDiaries.value ?: emptyList()
            } else {
                // 这里需要实现搜索逻辑
                // 暂时先显示所有日记
                value = _allDiaries.value?.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.content.contains(query, ignoreCase = true)
                } ?: emptyList()
            }
        }

        addSource(_allDiaries) { diaries ->
            val query = _searchQuery.value
            if (query.isNullOrBlank()) {
                value = diaries
            } else {
                value = diaries.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.content.contains(query, ignoreCase = true)
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun insert(diary: DiaryEntity) = viewModelScope.launch {
        repository.insert(diary)
    }

    fun update(diary: DiaryEntity) = viewModelScope.launch {
        repository.update(diary)
    }

    fun delete(diary: DiaryEntity) = viewModelScope.launch {
        repository.delete(diary)
    }
}

class DiaryViewModelFactory(private val repository: DiaryRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DiaryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DiaryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}