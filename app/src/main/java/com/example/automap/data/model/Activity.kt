package com.example.automap.data.model

import com.yandex.mapkit.geometry.Point

data class Activity(
    val id: String,
    val title: String,
    val description: String,
    val location: Point
)