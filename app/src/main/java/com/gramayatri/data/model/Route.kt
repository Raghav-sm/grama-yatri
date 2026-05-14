package com.gramayatri.data.model

data class Route(
    val id: String = "",
    val name: String = "",
    val stops: Map<String, Stop> = emptyMap()
)
