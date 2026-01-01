package com.liuziqi.a202305100203.diarybook.viewmodel

import androidx.lifecycle.*
import com.liuziqi.a202305100203.diarybook.DiaryEntity
import com.liuziqi.a202305100203.diarybook.DiaryRepository
import kotlinx.coroutines.launch

class DiaryViewModel(private val repository: DiaryRepository) : ViewModel() {

    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> = _searchQuery

    val diaries: LiveData<List<DiaryEntity>> = Transformations.switchMap(_searchQuery) { query ->
        if (query.isNullOrBlank()) {
            repository.allDiaries
        } else {
            repository.searchDiaries(query)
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

    fun deleteById(id: Int) = viewModelScope.launch {
        repository.deleteById(id)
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