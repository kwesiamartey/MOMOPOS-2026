package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.LoginData
import com.payswitch.momopos.Responses.LoginResponse
import retrofit2.Call
import retrofit2.http.*

interface LoginApi {

  /*  @Headers(
        //"Accept:application/json",
        "Content-type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA==")*/

    @POST("sendcode")
    fun loginUser(@Body newLoginData: LoginData):Call<LoginResponse>

}