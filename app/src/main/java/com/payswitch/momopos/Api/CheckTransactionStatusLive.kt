package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.CheckTransactionStatus
import com.payswitch.momopos.Responses.CheckTransactionStatusResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface CheckTransactionStatusLive {

    @POST("status")
    fun getCheckStatusLive(@Body checkTransactionStatus: CheckTransactionStatus) : Call<CheckTransactionStatusResponse>

}