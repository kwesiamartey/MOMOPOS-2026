package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.CheckStatusData
import com.payswitch.momopos.Responses.CheckStatusResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface CheckStatusApi {

    @POST("status")
    fun getCheckStatus(@Body newCheckStatusData: CheckStatusData) : Call<CheckStatusResponse>
}