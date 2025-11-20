package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.RegisterData
import com.payswitch.momopos.Responses.ResgisterResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface RegisterApi {
   @Headers(
        //"Accept:application/json",
        "Content-type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA==")
    @POST("senddata")
    fun resgister(@Body newRegisterData : RegisterData) : Call<ResgisterResponse>
}