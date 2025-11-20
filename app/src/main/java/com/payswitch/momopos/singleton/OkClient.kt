package com.payswitch.momopos.singleton

import android.content.Context
import android.os.Build
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Responses.CheckStatusDataResponse
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object OkClient {
    var okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.MINUTES)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request: Request =
                chain.request().newBuilder()
                    .addHeader("User-Agent", "com.payswitch.androidiosmpos")
                    .addHeader("X-App-Signature", "TELA--Y")
                    .addHeader("Authorization", "Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA==")
                    .addHeader("Content-type", "application/json")
                    .build()
            chain.proceed(request)
        } //This is used to add NetworkInterceptor.
        .build()



    fun okHttpClientSecond(db: DB) : OkHttpClient{
        return OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.MINUTES)
            .readTimeout(40, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request: Request =
                    chain.request().newBuilder().addHeader("User-Agent", "com.payswitch.androidiosmpos")
                        .addHeader("X-App-Signature", "TELA--Y")
                        .addHeader("Authorization", "Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA==")
                        .addHeader("App-Bind-Status", "1")
                        .addHeader("App-Phone-Status", "1")
                        .addHeader("App-Device-Id", "${Build.MODEL+ Build.ID+db.lstUser[0].APP_USER_PHONE+"momopos"}")
                        .addHeader("Merchant-Id", "${db.lstUser[0].APP_USER_MERCHANTID}")
                        .addHeader("Pos-Merchant-Id", "${db.lstUser[0].APP_USER_POS_MAERCHANTID}")
                        .addHeader("Pos-Terminal-Id", "${db.lstUser[0].APP_USER_POS_TERMINALID}")
                        .addHeader("App-Phone-Number", "${db.lstUser[0].APP_USER_PHONE}")
                        .build()
                chain.proceed(request)
            } //This is used to add NetworkInterceptor.
            .build()
    }



}




