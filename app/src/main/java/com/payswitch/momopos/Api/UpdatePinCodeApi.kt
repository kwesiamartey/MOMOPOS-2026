package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.UpdatePinCodeData
import com.payswitch.momopos.Responses.UpdatePinCodeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface UpdatePinCodeApi {

    @POST("momopos/account/pin/update")
    fun updatePinCode(@Body newUpdatePinCodeData: UpdatePinCodeData) :Call<UpdatePinCodeResponse>

}