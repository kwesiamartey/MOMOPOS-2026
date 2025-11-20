package com.payswitch.momopos

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.CheckTransactionStatusLive
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.Model.TransHistoryData
import com.payswitch.momopos.Responses.CheckTransactionStatusResponse
import com.payswitch.momopos.databinding.ActivityCheckTrasactionStatusLiveBinding
import com.payswitch.momopos.databinding.ActivityFailedPaymentBinding
import com.payswitch.momopos.singleton.OkClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ActivityCheckTrasactionStatusLive : AppCompatActivity() {


    val dbHelper = HistoryDbHelper(this)
    val db = DB(this)

    lateinit var _bind: ActivityCheckTrasactionStatusLiveBinding
    var com_name:String?=null
    val bind get() = _bind
    val mutex = Mutex()
    val scope = CoroutineScope(Dispatchers.Default)


    val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/payment/")
        .client(OkClient.okHttpClientSecond(db)).addConverterFactory(GsonConverterFactory.create()).build()

    val retrofitApi = retrofit.create(CheckTransactionStatusLive::class.java)



    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivityCheckTrasactionStatusLiveBinding.inflate(layoutInflater)
        val transaction_id = intent.getStringExtra("transaction_id")

        setContentView(bind.root)

        scope.launch {
            mutex.withLock {
                fetchATransactionStatus(
                    transaction_id!!,
                    db.lstUser[0].APP_USER_MERCHANTID!!,
                    db.lstUser[0].APP_USER_POS_TERMINALID!!,
                    db.lstUser[0].APP_USER_MERCHANTID!!,
                    db.lstUser[0].APP_USER_PHONE!!,
                    1,
                    1,
                    db.lstUser[0].APP_USER_DEVICEID.toString()
                )
            }
        }


        bind.apply {
            btnArrowBack.setOnClickListener {
                val intent = Intent(this@ActivityCheckTrasactionStatusLive, ActivityMobilePayment::class.java)
                startActivity(intent)
            }
        }
    }

    private suspend fun fetchATransactionStatus(
        transaction_id:String,
        pos_merchant_id:String,
        pos_terminal_id:String,
        merchant_id :String ,
        app_phone_number:String ,
        app_bind_status:Int,
        app_phone_status:Int,
        app_device_id:String
    ){
        delay(100)
        val checkTransactionStatus = com.payswitch.momopos.Model.CheckTransactionStatus(
            transaction_id = transaction_id,
            pos_merchant_id = pos_merchant_id,
            pos_terminal_id = pos_terminal_id,
            merchant_id = merchant_id,
            app_phone_number = app_phone_number,
            app_bind_status = app_bind_status,
            app_phone_status = app_phone_status,
            app_device_id = app_device_id
        )
        retrofitApi.getCheckStatusLive(checkTransactionStatus).enqueue(object:Callback<CheckTransactionStatusResponse>{
            override fun onResponse(
                p0: Call<CheckTransactionStatusResponse>,
                p1: Response<CheckTransactionStatusResponse>
            ) {
                val mResponse = p1.body()

                Log.i("aTransactionStatus", mResponse.toString())

            }

            override fun onFailure(
                p0: Call<CheckTransactionStatusResponse>,
                p1: Throwable
            ) {
                Log.i("aTransactionStatus", p1.toString())
            }
        })
    }

}