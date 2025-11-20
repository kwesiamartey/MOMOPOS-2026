package com.payswitch.momopos.Api

import com.payswitch.momopos.Responses.BalanceRespons
import retrofit2.Call
import retrofit2.http.POST

interface BalanceApi {
    @POST("balance")
    fun getBalance() : Call<BalanceRespons>
}