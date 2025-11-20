package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.BindData
import com.payswitch.momopos.Responses.BindResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface BindDeviceApi {

    /*@Headers(
        //"Accept:application/json",
        "Content-type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA=="
    )*/
    @POST("bind")
    fun bind(@Body newBindData : BindData) : Call<BindResponse>
}