package com.app.todotahiana.list

import java.io.Serializable as JavaSerializable
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
@Serializable
data class Task(
    @SerialName("id")
    val id: String,
    @SerialName("content")
    val title: String,
    @SerialName("description")
    val description: String = "Description!",
    @SerialName("checked")
    val isCompleted: Boolean = false
) : JavaSerializable