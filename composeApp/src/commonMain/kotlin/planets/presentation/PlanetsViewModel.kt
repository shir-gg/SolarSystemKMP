package planets.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import getPlatform
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import planets.domain.domain.Planet
import planets.domain.repository.PlanetsRepository

data class PlanetsState(
    val isLoading: Boolean = false,
    val planets: List<Planet> = emptyList(),
    val planet: Planet? = null,
    val message: String = "",
    val errorMessage: String? = null
)

class PlanetsViewModel(
    private val planetsRepository: PlanetsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PlanetsState())
    val state = _state.asStateFlow()

    init {
        getPlanets()
    }

    private fun getPlanets() {
        viewModelScope.launch(getPlatform().dispatcherIO) {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            val result = planetsRepository.getPlanets()
            result.onSuccess { planets ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        planets = planets,
                        errorMessage = null,
                        message = "Загружено ${planets.size} планет"
                    )
                }
            }.onFailure { exception ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        planets = emptyList(),
                        errorMessage = exception.message ?: "Неизвестная ошибка",
                        message = "Не удалось загрузить планеты"
                    )
                }
                exception.printStackTrace()
            }
        }
    }

    fun getPlanetById(planetId: Int) {
        viewModelScope.launch(getPlatform().dispatcherIO) {
            val result = planetsRepository.getPlanetById(planetId)

            result.onSuccess { planet ->
                _state.update { it.copy(planet = planet) }
            }.onFailure { exception ->
                _state.update {
                    it.copy(
                        planet = null,
                        errorMessage = exception.message ?: "Ошибка при загрузке планеты"
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    fun reloadPlanets() {
        getPlanets()
    }
}