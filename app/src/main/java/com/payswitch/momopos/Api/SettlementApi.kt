package com.payswitch.momopos.Api


import com.payswitch.momopos.Responses.SettlementResponse
import retrofit2.Call
import retrofit2.http.POST

interface SettlementApi {

    @POST("do")
    fun settle() : Call<SettlementResponse>
}