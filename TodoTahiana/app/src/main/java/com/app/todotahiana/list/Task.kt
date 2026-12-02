package com.app.todotahiana.list

import java.io.Serializable

data class Task(
    val id: String,
    val title: String,
    val description: String = "Description!"
): Serializable