package com.app.todotahiana.data

import com.app.todotahiana.list.Task
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.GET

@Serializable
data class TasksResponse(
    val results: List<Task>,
    @SerialName("next_cursor")
    val nextCursor: String? = null
)

interface TasksWebService {
    @GET("/api/v1/tasks")
    suspend fun fetchTasks(): Response<TasksResponse>
}