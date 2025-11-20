package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.Window
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Common.RetrofitProcessingAirTimeClass
import com.payswitch.momopos.Model.ProcessingAirTimeDAta
import com.payswitch.momopos.Responses.ProcessingAirTimeResponse
import com.payswitch.momopos.databinding.ActivityFinalAirtimePaymentBinding
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ActivityFinalProcessingAirtime : AppCompatActivity() {

    val baseUrl = "https://test-mpos.theteller.net/"


    lateinit var _bind: ActivityFinalAirtimePaymentBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityFinalAirtimePaymentBinding.inflate(layoutInflater)

        setContentView(bind.root)

        val dialog = Dialog(this@ActivityFinalProcessingAirtime)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)

        bind.apply {

            bind.btnCancelAirtimeProcess.setOnClickListener {
                val p = Intent(this@ActivityFinalProcessingAirtime, ActivityHomePage::class.java)
                startActivity(p)
            }
            bind.btnProcessAirtimeFinal.setOnClickListener {
                dialog.show()
                val newProcessingBuyAirTimeData = ProcessingAirTimeDAta()

                newProcessingBuyAirTimeData.amount = intent.getStringExtra("amount")
                newProcessingBuyAirTimeData.reference_id = intent.getStringExtra("reference_id")
                newProcessingBuyAirTimeData.recipient_mobile_number = bind.processingAirtimeRecipientFinal.text.toString()

                RetrofitProcessingAirTimeClass(this@ActivityFinalProcessingAirtime, baseUrl)
                    .retrofitApiProcess.getProcessingAirTime(newProcessingBuyAirTimeData).enqueue(object : Callback<ProcessingAirTimeResponse>{
                        override fun onFailure(call: Call<ProcessingAirTimeResponse>, t: Throwable) {
                            dialog.hide()
                            Toast.makeText(this@ActivityFinalProcessingAirtime, t.message, Toast.LENGTH_LONG).show()
                        }

                        override fun onResponse(
                            call: Call<ProcessingAirTimeResponse>,
                            response: Response<ProcessingAirTimeResponse>
                        ) {
                            val mResponse = response?.body()
                            //Toast.makeText(this@ActivityFinalProcessingAirtime, mResponse?.toString(), Toast.LENGTH_LONG).show()
                            if (response.isSuccessful) {
                                if (mResponse!!.status == 200.toString() &&
                                    mResponse.message == "Your airtime has been successfully dispersed"
                                ) {
                                    dialog.hide()
                                    val dialog1 = Dialog(this@ActivityFinalProcessingAirtime)
                                    dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE)
                                    dialog1.setContentView(R.layout.activity_buy_air_time_success_layout)
                                    dialog1.findViewById<TextView>(R.id.airtime_successs).text = mResponse.message!!.toString()
                                    dialog1.setCanceledOnTouchOutside(false)
                                    dialog1.show()
                                    dialog1.findViewById<Button>(R.id.btn_buy_close).setOnClickListener {
                                        val s = Intent(
                                            this@ActivityFinalProcessingAirtime,
                                            ActivityHomePage::class.java
                                        )
                                        startActivity(s)
                                    }
                                } else if (response.isSuccessful) {
                                    if (mResponse!!.status == 200.toString() &&
                                        mResponse.message == "An expection occured while proccessing transaction however airtime was dispersed"
                                    ) {
                                        dialog.hide()
                                        val dialog1 = Dialog(this@ActivityFinalProcessingAirtime)
                                        dialog1.requestWindowFeature(Window.FEATURE_NO_TITLE)
                                        dialog1.setContentView(R.layout.activity_final_airtime_retry)
                                        dialog1.findViewById<TextView>(R.id.airtime_successs).text = mResponse.message!!.toString()
                                        dialog1.setCanceledOnTouchOutside(false)
                                        dialog1.show()
                                        dialog1.findViewById<Button>(R.id.btn_buy_close).setOnClickListener {
                                            val s = Intent(
                                                this@ActivityFinalProcessingAirtime,
                                                ActivityHomePage::class.java
                                            )
                                            startActivity(s)
                                        }
                                    } else if (mResponse!!.status == 411.toString()) {
                                        dialog.hide()
                                        val dialog2 = Dialog(this@ActivityFinalProcessingAirtime)
                                        dialog2.requestWindowFeature(Window.FEATURE_NO_TITLE)
                                        dialog2.setContentView(R.layout.activity_failed_air_time)
                                        dialog2.findViewById<TextView>(R.id.airtime_successs).text = mResponse.message!!.toString()
                                        dialog2.setCanceledOnTouchOutside(false)
                                        dialog2.show()
                                        dialog2.findViewById<Button>(R.id.btn_fail_close).setOnClickListener {
                                            val r = Intent(
                                                this@ActivityFinalProcessingAirtime,
                                                ActivityHomePage::class.java
                                            )
                                            startActivity(r)
                                        }
                                    }
                                }
                            }
                        }
                    })
            }
        }
    }
}