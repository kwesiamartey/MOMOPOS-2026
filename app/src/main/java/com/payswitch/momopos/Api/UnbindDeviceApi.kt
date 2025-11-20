package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.UnbindData
import com.payswitch.momopos.Responses.UnbindResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface UnbindDeviceApi {

    @POST("momopos/unbind")
    fun unbindDevice(@Body newUnbindData: UnbindData) : Call<UnbindResponse>
}