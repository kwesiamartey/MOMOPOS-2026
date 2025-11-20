package com.payswitch.momopos

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.payswitch.momopos.Api.SettlementHistoryApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Responses.SettlementResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityListOfSettlementHistoryBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivitySettlementHistoryDetails : AppCompatActivity() {

    val db = DB(this)

    val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/")
            .client(OkClient.okHttpClientSecond(db))
            .addConverterFactory(GsonConverterFactory.create()).build()
    val retrofitApi = retrofit.create(SettlementHistoryApi::class.java)

    lateinit var _bind: ActivityListOfSettlementHistoryBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivityListOfSettlementHistoryBinding.inflate(layoutInflater)

        setContentView(R.layout.activity_list_of_settlement_history)

        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        bind.settlementListRecyclerview.layoutManager = layoutManager

        retrofitApi.getSettlementHistoryToday().enqueue(object : Callback<SettlementResponse>{
            override fun onFailure(call: Call<SettlementResponse>, t: Throwable) {
                Toast.makeText(this@ActivitySettlementHistoryDetails, t.message, Toast.LENGTH_LONG).show()
            }

            override fun onResponse(
                call: Call<SettlementResponse>,
                response: Response<SettlementResponse>
            ) {
                val mResponse = response.body()
                if(response.isSuccessful){
                    if(mResponse!!.status == 200.toString()){
                        Toast.makeText(this@ActivitySettlementHistoryDetails, mResponse.message!!.toString(), Toast.LENGTH_LONG).show()
                    }
                }

            }

        })

    }
}