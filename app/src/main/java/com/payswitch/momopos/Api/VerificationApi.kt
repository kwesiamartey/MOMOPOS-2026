package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.VerifyData
import com.payswitch.momopos.Responses.VerifyResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface VerificationApi {
/*    //@FormUrlEncoded
    @Headers(
        //"Accept:application/json",
        "Content-type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA=="
    )*/
    @POST("verifycode")
    fun verifyCode(@Body newVerifyData : VerifyData) : Call<VerifyResponse>

/*
    @Headers(
        //"Accept:application/json",
        "Content-type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA=="
    )*/
    @POST("resendcode")
    fun resendCodeAgain(@Body newVerifyData : VerifyData) : Call<VerifyResponse>
}