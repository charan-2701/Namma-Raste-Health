package com.nammaraste.health.ui.roads

import androidx.lifecycle.*
import com.nammaraste.health.data.local.entity.Road
import com.nammaraste.health.data.repository.RoadRepository
import com.nammaraste.health.util.HealthCalculator

class RoadsViewModel(private val repository: RoadRepository) : ViewModel() {

    // Search query
    private val _searchQuery = MutableLiveData("")

    // Roads from DB — switches between search and full list
    val roads: LiveData<List<Road>> = _searchQuery.switchMap { query ->
        if (query.isBlank()) repository.getAllRoads()
        else repository.searchRoads(query)
    }

    // Active filter
    private val _activeFilter = MutableLiveData("All")

    // Live scores map — roadId → live health score
    private val _liveScores = MutableLiveData<Map<Int, Int>>(emptyMap())

    // Final filtered list — uses LIVE scores for filtering
    val filteredRoads: LiveData<List<Road>> = MediatorLiveData<List<Road>>().apply {
        fun update() {
            val roadList = roads.value        ?: return
            val filter   = _activeFilter.value ?: "All"
            val scores   = _liveScores.value   ?: emptyMap()

            value = if (filter == "All") {
                roadList
            } else {
                roadList.filter { road ->
                    // Use LIVE score, fall back to base if not loaded yet
                    val liveScore = scores[road.id] ?: road.baseHealthScore
                    val label = HealthCalculator.getStatusLabel(liveScore)
                    label == filter
                }
            }
        }
        addSource(roads)        { update() }
        addSource(_activeFilter){ update() }
        addSource(_liveScores)  { update() }
    }

    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setFilter(filter: String)     { _activeFilter.value = filter }

    // Called by fragment when live score arrives for a road
    fun updateScore(roadId: Int, score: Int) {
        val current = _liveScores.value?.toMutableMap() ?: mutableMapOf()
        if (current[roadId] != score) {
            current[roadId] = score
            _liveScores.value = current
        }
    }

    fun getLiveHealthScore(road: Road): LiveData<Int> =
        repository.getLiveHealthScore(road)
}