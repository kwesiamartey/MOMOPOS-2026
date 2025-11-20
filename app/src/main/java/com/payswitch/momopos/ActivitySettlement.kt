package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.SettlementApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.SettlementDBHelper
import com.payswitch.momopos.Model.SettleData
import com.payswitch.momopos.Responses.SettlementResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivitySettlementBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class ActivitySettlement : AppCompatActivity() {

    val db = DB(this)

    val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/settlement/")
            .client(OkClient.okHttpClientSecond(db))
            .addConverterFactory(GsonConverterFactory.create()).build()
    val retrofitApi = retrofit.create(SettlementApi::class.java)

    lateinit var _bind: ActivitySettlementBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivitySettlementBinding.inflate(layoutInflater)

        setContentView(bind.root)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)

        bind.apply {
            btnSettlementHistory.setOnClickListener {
                val ints = Intent(this@ActivitySettlement, ActivitySettlementHistory::class.java)
                startActivity(ints)
                finish()
            }

            btnSettlementClose.setOnClickListener {
                val intent = Intent(this@ActivitySettlement, ActivityHomePage::class.java)
                startActivity(intent)
                finish()
            }

            btnSettlementContinue.setOnClickListener {
                dialog.show()
                retrofitApi.settle().enqueue(object : Callback<SettlementResponse> {
                    override fun onFailure(call: Call<SettlementResponse>, t: Throwable) {
                        dialog.hide()
                        Toast.makeText(this@ActivitySettlement, t.message, Toast.LENGTH_LONG).show()
                    }
                    override fun onResponse(
                        call: Call<SettlementResponse>,
                        response: Response<SettlementResponse>
                    ) {
                        val mResponse = response.body()
                        if (response.isSuccessful) {
                            if(mResponse!!.status == 200.toString()){

                                val s = SimpleDateFormat("dd/MM/yyyy")//,hh:mm:ss
                                val format: String = s.format(Date())
                                val timeStamp = format

                                val ss = SimpleDateFormat("hh:mm:ss")//,hh:mm:ss
                                val format_time: String = ss.format(Date())
                                val timeSt = format_time

                                val settlementHistoryDb = SettlementDBHelper(this@ActivitySettlement)
                                dialog.hide()
                                settlementMessage.text = mResponse!!.message!!.toString()
                                settlementTotalValue.text ="Total Value: "+ mResponse.data!!.total_value!!.toString()
                                settlementTotalVolume.text ="Total Volume: "+ mResponse.data!!.total_volume!!.toString()
                                settlementTotalCharge.text ="Total Charge: "+ mResponse.data.total_charge!!.toString()
                                settlementTotalNet.text = "Total Net: "+ mResponse.data.total_net!!.toString()


                                val settleData = SettleData()
                                settleData.total_value = mResponse.data.total_value!!.toString()
                                settleData.total_volume = mResponse.data.total_volume!!.toString()
                                settleData.total_charge = mResponse.data.total_charge!!.toString()
                                settleData.total_net = mResponse.data.total_net!!.toString()
                                settleData.message = mResponse.message!!.toString()
                                settleData.date = timeStamp
                                settleData.time = timeSt
                                settlementHistoryDb.insertIntoSettlementDatabase(settleData)
                                Log.i("Settlement Info", settleData.toString())

                            }else if(mResponse!!.status == 411.toString()){
                                dialog.hide()
                                settlementMessage.text = mResponse!!.message!!.toString()
                            }
                        }
                    }
                })
            }

        }
    }
}