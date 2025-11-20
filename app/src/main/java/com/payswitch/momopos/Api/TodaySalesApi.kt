package com.payswitch.momopos.Api


import com.payswitch.momopos.Responses.TodaysSaleResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.POST

interface TodaySalesApi {
    @POST("today")
    fun getTodaySales() : Call<TodaysSaleResponse>
}