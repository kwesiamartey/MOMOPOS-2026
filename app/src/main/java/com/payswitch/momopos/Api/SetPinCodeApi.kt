package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.SetPinCodeData
import com.payswitch.momopos.Responses.SetPinCodeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface SetPinCodeApi {

    @POST("momopos/account/pin/set")
    fun setPinCode(@Body newSetPinCodeData: SetPinCodeData) : Call<SetPinCodeResponse>
}