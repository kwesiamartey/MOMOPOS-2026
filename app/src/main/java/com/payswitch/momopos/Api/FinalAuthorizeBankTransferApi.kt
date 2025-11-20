package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.Authorize_final_transfer_Data
import com.payswitch.momopos.Responses.Authorize_final_transfer_Response
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface FinalAuthorizeBankTransferApi {

    @POST("momopos/transfer/bank/authorize")
    fun authoriseTransfer(@Body newAuthorize_final_transfer_Data: Authorize_final_transfer_Data) : Call<Authorize_final_transfer_Response>
}