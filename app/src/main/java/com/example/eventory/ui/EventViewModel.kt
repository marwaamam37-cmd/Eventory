package com.example.eventory.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.eventory.data.EventRepository
import com.example.eventory.data.Result
import com.example.eventory.data.local.entity.EventEntity
import kotlinx.coroutines.launch

class EventViewModel(private val repository: EventRepository) : ViewModel() {
    private val _searchQuery = MutableLiveData<String>()
    val searchResult: LiveData<Result<List<EventEntity>>> = _searchQuery.switchMap { query ->
        repository.searchEvents(query)
    }
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
    fun getUpcomingEvents() = repository.getEvents(1)
    fun getFinishedEvents() = repository.getEvents(0)
    fun getFavoriteEvents() = repository.getFavoriteEvents()
    fun getEventDetail(id: String) = repository.getEventDetail(id)
    
    fun setFavoriteEvent(event: EventEntity, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.setEventFavorite(event, isFavorite)
        }
    }
    
    fun getThemeSettings(): LiveData<Boolean> {
        return repository.getThemeSetting().asLiveData()
    }
    fun saveThemeSetting(isDarkModeActive: Boolean) {
        viewModelScope.launch {
            repository.saveThemeSetting(isDarkModeActive)
        }
    }

    fun getReminderSettings(): LiveData<Boolean> {
        return repository.getReminderSetting().asLiveData()
    }

    fun saveReminderSetting(isReminderActive: Boolean) {
        viewModelScope.launch {
            repository.saveReminderSetting(isReminderActive)
        }
    }
}
