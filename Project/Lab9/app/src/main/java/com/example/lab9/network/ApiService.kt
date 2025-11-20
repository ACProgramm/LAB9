package com.example.lab9.network

import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @GET("tasks/")
    fun getTasks(): Call<List<Task>>

    @POST("tasks/")
    fun createTask(@Body task: Task): Call<Task>

    @DELETE("tasks/{id}")
    fun deleteTask(@Path("id") id: Int): Call<Unit>
}
