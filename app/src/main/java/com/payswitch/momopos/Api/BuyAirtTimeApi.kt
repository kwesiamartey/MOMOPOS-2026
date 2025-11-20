package com.payswitch.momopos.Api


import com.payswitch.momopos.Model.BuyAirTimeData
import com.payswitch.momopos.Model.ProcessingAirTimeDAta
import com.payswitch.momopos.Responses.BuyAirtimeResponse
import com.payswitch.momopos.Responses.ProcessingAirTimeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface BuyAirtTimeApi {

    @POST("momopos/payment/momo/airtime/initiate")
    fun buyAirTime(@Body newBuyAirTimeData: BuyAirTimeData) : Call<BuyAirtimeResponse>

    @POST("momopos/payment/momo/airtime/process")
    fun getProcessingAirTime(@Body newProcessingBuyAirTimeData: ProcessingAirTimeDAta) : Call<ProcessingAirTimeResponse>


}