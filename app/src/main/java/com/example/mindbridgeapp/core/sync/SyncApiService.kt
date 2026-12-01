package com.example.mindbridgeapp.core.sync

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface SyncApiService {

    @POST("api/v1/sync/push")
    suspend fun push(
        @Body request: SyncPushRequest
    ): Response<SyncPushResponse>

    @GET("api/v1/sync/pull")
    suspend fun pull(
        @Query("since") sinceMillis: Long
    ): Response<SyncPullResponse>
}
