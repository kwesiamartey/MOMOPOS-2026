package com.payswitch.momopos.Common

import android.content.Context
import android.os.Build
import com.payswitch.momopos.Api.BuyAirtTimeApi
import com.payswitch.momopos.Api.GetNotificationMessagesApi
import com.payswitch.momopos.DBHelper.DB
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClass(context: Context, var url:String) {
    val db = DB(context = context)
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
                    .addHeader("App-Bind-Status", "1")
                    .addHeader("App-Phone-Status", "1")
                    .addHeader("App-Device-Id", "${Build.MODEL+Build.ID+db.lstUser[0].APP_USER_PHONE+"momopos"}")
                    .addHeader("Merchant-Id", "${db.lstUser[0].APP_USER_MERCHANTID}")
                    .addHeader("Pos-Merchant-Id", "${db.lstUser[0].APP_USER_POS_MAERCHANTID}")
                    .addHeader("Pos-Terminal-Id", "${db.lstUser[0].APP_USER_POS_TERMINALID}")
                    .addHeader("App-Phone-Number", "${db.lstUser[0].APP_USER_PHONE}")
                    .build()
            chain.proceed(request)
        } //This is used to add NetworkInterceptor.
        .build()
    val retrofit = Retrofit.Builder().baseUrl(url)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()
    val retrofitApi = retrofit.create(BuyAirtTimeApi :: class.java)
}

class RetrofitProcessingAirTimeClass(context: Context, var url:String) {
    val db = DB(context = context)
    var okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.MINUTES)
        .readTimeout(1, TimeUnit.MINUTES)
        .writeTimeout(1, TimeUnit.MINUTES)
        .addInterceptor { chain ->
            val request: Request =
                chain.request().newBuilder().addHeader(
                        "User-Agent", "com.payswitch.androidiosmpos"
                    )
                    .addHeader("X-App-Signature", "TELA--Y")
                    .addHeader("Authorization", "Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA==")
                    .addHeader("App-Bind-Status", "1")
                    .addHeader("App-Phone-Status", "1")
                    .addHeader("App-Device-Id", "${Build.ID}")
                    .addHeader("Merchant-Id", "${db.lstUser[0].APP_USER_MERCHANTID}")
                    .addHeader("Pos-Merchant-Id", "${db.lstUser[0].APP_USER_POS_MAERCHANTID}")
                    .addHeader("Pos-Terminal-Id", "${db.lstUser[0].APP_USER_POS_TERMINALID}")
                    .addHeader("App-Phone-Number", "${db.lstUser[0].APP_USER_PHONE}")
                    .build()
            chain.proceed(request)
        } //This is used to add NetworkInterceptor.
        .build()
    val retrofitProcess = Retrofit.Builder().baseUrl(url)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()
    val retrofitApiProcess = retrofitProcess.create(BuyAirtTimeApi :: class.java)
}

class RetrofitGetMessageClass(context: Context, var url:String) {
    val db = DB(context = context)
    var okHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.MINUTES)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request: Request =
                chain.request().newBuilder()
                    .addHeader("User-Agent", "com.payswitch.androidiosmpos")
                    .addHeader("X-App-Signature", "TELA--Y")
                    .addHeader("Authorization", "Basic TVBPUy1ZOiNUaGV0ZWxsZXJfTVBPU0BfMjAyMA==")
                    .addHeader("App-Bind-Status", "1")
                    .addHeader("App-Phone-Status", "1")
                    .addHeader("App-Device-Id", "${Build.MODEL+Build.ID+db.lstUser[0].APP_USER_PHONE+"momopos"}")
                    .addHeader("Merchant-Id", "${db.lstUser[0].APP_USER_MERCHANTID}")
                    .addHeader("Pos-Merchant-Id", "${db.lstUser[0].APP_USER_POS_MAERCHANTID}")
                    .addHeader("Pos-Terminal-Id", "${db.lstUser[0].APP_USER_POS_TERMINALID}")
                    .addHeader("App-Phone-Number", "${db.lstUser[0].APP_USER_PHONE}")
                    .build()
            chain.proceed(request)
        } //This is used to add NetworkInterceptor.
        .build()
    val retrofitMessage = Retrofit.Builder().baseUrl(url)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()
    val retrofitApiGetMessage = retrofitMessage.create(GetNotificationMessagesApi :: class.java)
}