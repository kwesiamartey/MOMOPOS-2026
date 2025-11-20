package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.MobiletransferData
import com.payswitch.momopos.Responses.MobileTransferResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface MobileTransferApi {

    @POST("momopos/transfer/initiate")
    fun mobileTransfer(@Body bnewMobiletransferData: MobiletransferData) : Call<MobileTransferResponse>

}