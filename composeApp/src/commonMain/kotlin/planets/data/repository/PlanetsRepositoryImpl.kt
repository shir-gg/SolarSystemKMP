package planets.data.repository

import planets.data.service.PlanetsService
import planets.domain.domain.Planet
import planets.domain.repository.PlanetsRepository

class PlanetsRepositoryImpl(
    private val service: PlanetsService,
) : PlanetsRepository {

    override fun getPlanets(): Result<List<Planet>> {
        return runCatching {
            //throw RuntimeException()
            val planets = service.getPlanets()
            if (planets.isEmpty()) {
                throw IllegalStateException("Не удалось загрузить планеты: список пуст")
            }
            planets
        }
    }

    override fun getPlanetById(planetId: Int): Result<Planet?> {
        return runCatching {
            val planet = service.getPlanetById(planetId)
            if (planet == null) {
                throw NoSuchElementException("Планета с id $planetId не найдена")
            }
            planet
        }
    }
}

