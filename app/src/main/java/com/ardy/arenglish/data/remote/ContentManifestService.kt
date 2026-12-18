package com.ardy.arenglish.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Streaming
import retrofit2.http.Url

interface ContentManifestService {
    @GET("manifest.json")
    suspend fun fetchManifest(): ManifestResponseDto

    @Streaming
    @GET
    suspend fun downloadPack(@Url url: String): ResponseBody
}
