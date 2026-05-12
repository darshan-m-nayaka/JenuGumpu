package com.jenugumpu.app.data.remote.api

import com.jenugumpu.app.data.remote.model.PriceApiResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PriceApiService {

    /**
     * Fetches honey market prices from a public price API.
     * In production, replace with actual government / market API endpoint.
     */
    @GET("9ef84268-d588-465a-a308-a864a43d0070")
    suspend fun getHoneyPrices(
        @Query("api-key") apiKey: String,
        @Query("format") format: String = "json",
        @Query("filters[commodity]") commodity: String = "Honey",
        @Query("limit") limit: Int = 50
    ): Response<PriceApiResponse>
}
