package com.app.todotahiana.data

import retrofit2.Response
import retrofit2.http.GET

interface UserWebService {
    @GET("/api/v1/user")
    suspend fun fetchUser(): Response<User>
}