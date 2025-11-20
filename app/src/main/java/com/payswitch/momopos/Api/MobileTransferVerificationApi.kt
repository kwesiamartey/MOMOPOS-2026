package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.MobileTransferVerificationData
import com.payswitch.momopos.Responses.MobileTransferResponseFinal
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface MobileTransferVerificationApi {

    @POST("momopos/transfer/process")
    fun verifyMobileTransfer(@Body newMobileTransferVerificationData: MobileTransferVerificationData) : Call<MobileTransferResponseFinal>
}