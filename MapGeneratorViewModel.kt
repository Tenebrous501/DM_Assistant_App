package com.jayas.dm_assistant.ui.map

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.SavedMap // ADD THIS IMPORT
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class MapGeneratorViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _map = MutableLiveData<Array<Array<MapTile>>>(emptyArray())
    val map: LiveData<Array<Array<MapTile>>> = _map

    private val mapGenerator = MapGenerator(repository)

    fun generateMap(width: Int, height: Int, partyLevel: Int, monsterCount: Int, itemCount: Int, environment: String) {
        viewModelScope.launch {
            try {
                _map.value = mapGenerator.generateMap(width, height, partyLevel, monsterCount, itemCount, environment)
            } catch (e: Exception) {
                Log.e("MapGeneratorViewModel", "Error generating map: ${e.message}", e)
                _map.value = emptyArray() // Revert to an empty array on error
            }
        }
    }

    fun saveCurrentMap(name: String) {
        viewModelScope.launch {
            _map.value?.let { currentMapData ->
                val savedMap = SavedMap(name = name, mapData = currentMapData)
                repository.insertSavedMap(savedMap)
            }
        }
    }

    fun loadMapById(id: Int) {
        viewModelScope.launch {
            val savedMap = repository.getSavedMapById(id)
            savedMap?.let {
                _map.value = it.mapData
            }
        }
    }
}