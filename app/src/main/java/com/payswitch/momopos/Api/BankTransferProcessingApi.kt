package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.BankTransferProcessData
import com.payswitch.momopos.Responses.BankTransferProcessingResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface BankTransferProcessingApi {

    @POST("momopos/transfer/process")
    fun bankTransferPending(@Body newBankTransferProcessData: BankTransferProcessData): Call<BankTransferProcessingResponse>
}