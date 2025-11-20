package com.payswitch.momopos.Api


import com.payswitch.momopos.Responses.SettlementResponse
import retrofit2.Call
import retrofit2.http.POST

interface SettlementHistoryApi {
    @POST("settlement/today")
    fun getSettlementHistoryToday() : Call<SettlementResponse>
    @POST("momopos/settlement/yesterday")
    fun getSettlementHistoryYesterday() : Call<List<SettlementResponse>>
    @POST("momopos/settlement/thisweek")
    fun getSettlementHistoryThisweek() : Call<List<SettlementResponse>>
    @POST("momopos/settlement/lastweek")
    fun getSettlementHistoryLastweek() : Call<List<SettlementResponse>>
    @POST("momopos/settlement/thismonth")
    fun getSettlementHistoryThismonth() : Call<List<SettlementResponse>>
}