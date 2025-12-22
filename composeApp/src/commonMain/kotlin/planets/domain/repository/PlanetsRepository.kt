package planets.domain.repository

import planets.domain.domain.Planet
import kotlin.Result

interface PlanetsRepository {
    fun getPlanets(): Result<List<Planet>>
    fun getPlanetById(planetId: Int): Result<Planet?>
}