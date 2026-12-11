package com.example.automap.data.model

import com.yandex.mapkit.geometry.Point

data class User(
    val id: String,
    val name: String,
    val carModel: String,
    val location: Point
)