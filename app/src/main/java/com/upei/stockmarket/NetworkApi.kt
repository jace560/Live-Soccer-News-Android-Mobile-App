package com.upei.stockmarket

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface RetrofitApi {

    @GET("/query")
    fun findStock(
        @Query("function") function: String = "SYMBOL_SEARCH",
        @Query("keywords") keywords: String,
        @Query("apikey") key: String = "EQ3EHO8ZPHA75RWO"
    ): Call<StocksResult>


    @GET("/query")
    fun stockQuote(
        @Query("function") function: String = "GLOBAL_QUOTE",
        @Query("symbol") symbol: String,
        @Query("apikey") key: String = "EQ3EHO8ZPHA75RWO"
    ): Call<StockQuoteResult>
}