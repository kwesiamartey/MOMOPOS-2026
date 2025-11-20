package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.Authorize_device_data
import com.payswitch.momopos.Responses.Authorize_Device_response
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface Authorize_Device_Api {


/*    @Headers(
        "Content-Type:application/json",
        "User-Agent:com.payswitch.androidiosmpos",
        "X-App-Signature:TELA--Y",
        "Authorization:Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA=="
    )*/

    @POST("reset")
    fun authorize(@Body newAuthorize_device_data : Authorize_device_data) : Call<Authorize_Device_response>
}