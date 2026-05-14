package com.gramayatri.data.model

data class Stop(
    val name: String = "",
    val order: Int = 0,
    val scheduled_departure: String = "",
    val avg_travel_time_to_next: Int = 0 // minutes to the next stop
)
