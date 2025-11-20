package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.ResettingAuthorisationCodeData
import com.payswitch.momopos.Responses.ResettingAuthorisationCodeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ResettingAuthorisationCodeApi {

  /*  @Headers(
        "Accept:application/json",
        "Content-Type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA=="
    )*/
    @POST("update")
    fun reset_Authorisation_account(@Body newResettingAuthorisationCodeData : ResettingAuthorisationCodeData) : Call<ResettingAuthorisationCodeResponse>
}