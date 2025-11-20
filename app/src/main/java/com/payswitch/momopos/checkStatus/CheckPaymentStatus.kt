package com.payswitch.momopos.checkStatus

import android.app.Application
import android.app.Dialog
import android.content.Context
import android.os.Build
import android.view.View
import android.widget.Toast
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.CheckStatusApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.CheckStatusData
import com.payswitch.momopos.R
import com.payswitch.momopos.Responses.CheckStatusDataResponse
import com.payswitch.momopos.Responses.CheckStatusResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class CheckPaymentStatus(val context:Context, val trans_id:String) {
    val db = DB(context)
    val checkStatusDataResponse = CheckStatusDataResponse()

    var okHttpClient = OkHttpClient.Builder()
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

    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/transaction/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(CheckStatusApi::class.java)

    lateinit var viewModelClass : ViewModelClass


    init {
        getCheckStatus(context,trans_id)
    }


    fun getCheckStatus(context: Context, transaction_id:String){
        var progressBar = Dialog(context)
        progressBar.setContentView(R.layout.activity_toast_progress_bar)
        progressBar.show()

        val newChectkHistoryStatus = CheckStatusData()
        newChectkHistoryStatus.transaction_id = transaction_id

        retrofitApi.getCheckStatus(newChectkHistoryStatus).enqueue(object :
            Callback<CheckStatusResponse> {
            override fun onResponse(
                call: Call<CheckStatusResponse>,
                response: Response<CheckStatusResponse>,
            ) {
                val mResponse = response.body()!!

                if(response.isSuccessful){
                    if(response.code() == 200){
                        progressBar.hide()
                        Toast.makeText(context, mResponse.toString(), Toast.LENGTH_LONG).show()
                    }
                }
            }
            override fun onFailure(call: Call<CheckStatusResponse>, t: Throwable) {
                Toast.makeText(context, t.message.toString(), Toast.LENGTH_LONG).show()
            }
        })
    }
}