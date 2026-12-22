package com.app.todotahiana.list

import java.io.Serializable as JavaSerializable
import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String,
    val title: String,
    val description: String = "Description!"
) : JavaSerializable