package com.payswitch.momopos.Api

import com.payswitch.momopos.Model.AppVersionData
import com.payswitch.momopos.Responses.AppVersionResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface AppVersionApi {
    @POST("momopos/app/version")
    fun getAppVersion(@Body newAppVersionData: AppVersionData) : Call<AppVersionResponse>
}