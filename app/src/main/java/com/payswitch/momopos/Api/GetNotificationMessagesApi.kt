package com.payswitch.momopos.Api


import com.payswitch.momopos.Responses.GetNotificationMessageResponse
import com.payswitch.momopos.Responses.MessagesData
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST

interface GetNotificationMessagesApi {
    @POST("momopos/information/get")
    fun getMessageMotification() : Call<GetNotificationMessageResponse>
}