package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.CompareDeviceData
import com.payswitch.momopos.Responses.CompareDeviceResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface CompareDeviceApi {
    @POST("device/authorization")
    fun compareDevice(@Body newCompareDeviceData : CompareDeviceData) : Call<CompareDeviceResponse>
}