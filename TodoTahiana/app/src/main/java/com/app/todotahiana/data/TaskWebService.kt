package com.app.todotahiana.data

import com.app.todotahiana.list.Task
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
data class TasksResponse(
    val results: List<Task>,
    @SerialName("next_cursor")
    val nextCursor: String? = null
)

interface TasksWebService {
    @GET("/api/v1/tasks")
    suspend fun fetchTasks(): Response<TasksResponse>

    @POST("/api/v1/tasks")
    suspend fun create(@Body task: Task): Response<Task>

    @POST("/api/v1/tasks/{id}")
    suspend fun update(@Body task: Task, @Path("id") id: String = task.id): Response<Task>

    @DELETE("/api/v1/tasks/{id}")
    suspend fun delete(@Path("id") id: String): Response<Unit>

    @POST("/api/v1/tasks/{id}/close")
    suspend fun close(@Path("id") id: String): Response<Unit>

    @POST("/api/v1/tasks/{id}/reopen")
    suspend fun reopen(@Path("id") id: String): Response<Unit>
}