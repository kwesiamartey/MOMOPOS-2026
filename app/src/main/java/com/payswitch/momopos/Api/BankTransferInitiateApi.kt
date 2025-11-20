package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.BankTransferInitiateData
import com.payswitch.momopos.Responses.BankTransferInitiateResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface BankTransferInitiateApi {

    @POST("momopos/transfer/initiate")
    fun bankTransferInitiate(@Body newbankTransferInitiateData: BankTransferInitiateData): Call<BankTransferInitiateResponse>
}