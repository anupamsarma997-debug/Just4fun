package com.example.model

data class AstrologicalChart(
    val housePlacements: Map<Int, List<String>>, // House number (1-12) to list of planet names/abbr
    val houseSigns: Map<Int, Int> // House number to sign number (1-12)
)

data class PlanetPosition(
    val name: String,
    val sign: String,
    val degree: Double,
    val house: Int
)

data class MahaDasha(
    val planet: String,
    val startDate: String,
    val endDate: String
)

data class AntarDasha(
    val planet: String,
    val startDate: String,
    val endDate: String
)

data class DashaInfo(
    val currentMahaDasha: MahaDasha,
    val currentAntarDasha: AntarDasha,
    val upcomingDashas: List<MahaDasha>
)

data class RajYogaInfo(
    val name: String,
    val description: String,
    val isApplicable: Boolean
)

data class KundliData(
    val name: String,
    val dob: String,
    val tob: String,
    val place: String,
    val gender: String,
    val lagna: String,
    val planets: List<PlanetPosition>,
    val charts: Map<String, AstrologicalChart>, // "D1", "D2", "D3", "D4", "D6", "D9", "D10", "D60"
    val rajYogas: List<RajYogaInfo>,
    val dasha: DashaInfo,
    val auspiciousDirections: Map<String, String>, // e.g. "Career", "Finance" -> Direction
    val generalPredictions: Map<String, String>, // "personality", "career", "health", etc.
    val limitationsWarning: String
)
