package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.FinalPaymentData
import com.payswitch.momopos.Model.PaymentData
import com.payswitch.momopos.Responses.FinalPaymentResponse
import com.payswitch.momopos.Responses.PaymentResponse
import retrofit2.Call
import retrofit2.http.*




interface PaymentApi  {
    @POST("initiate")
    fun makePayment(@Body newPaymentData : PaymentData): Call<PaymentResponse>

    @POST("process")
    fun finalPayment(@Body newFinalPaymentData : FinalPaymentData): Call<FinalPaymentResponse>
}
