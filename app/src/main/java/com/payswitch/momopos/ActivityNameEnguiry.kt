package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.FinalAuthorizeBankTransferApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.Authorize_final_transfer_Data
import com.payswitch.momopos.Responses.Authorize_final_transfer_Response
import com.payswitch.momopos.databinding.ActivityHistoryBinding
import com.payswitch.momopos.databinding.ActivityNameEngiuryLayoutBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityNameEnguiry : AppCompatActivity() {
    val db = DB(this)

    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(FinalAuthorizeBankTransferApi::class.java)

    lateinit var _bind: ActivityNameEngiuryLayoutBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityNameEngiuryLayoutBinding.inflate(layoutInflater)

        setContentView(R.layout.activity_name_engiury_layout)

        bind.apply {

            txtSuccess.text = intent.getStringExtra("status")
            txtReferenceId.text = intent.getStringExtra("reference_id")
            txtAccountName.text = intent.getStringExtra("account_name")
            txtReason.text = intent.getStringExtra("reason")


            val dialog = Dialog(this@ActivityNameEnguiry)
            dialog.setContentView(R.layout.activity_toast_progress_bar)
            dialog.setCanceledOnTouchOutside(false)


            btnTransferFund.setOnClickListener {
                dialog.show()
                val authorizeFinalTransferData = Authorize_final_transfer_Data()
                authorizeFinalTransferData.reference_id = intent.getStringExtra("reference_id")
                retrofitApi.authoriseTransfer(authorizeFinalTransferData)
                    .enqueue(object : Callback<Authorize_final_transfer_Response> {
                        override fun onFailure(
                            call: Call<Authorize_final_transfer_Response>,
                            t: Throwable
                        ) {
                            dialog.hide()
                            Toast.makeText(this@ActivityNameEnguiry, t.message, Toast.LENGTH_LONG)
                                .show()
                        }

                        override fun onResponse(
                            call: Call<Authorize_final_transfer_Response>,
                            response: Response<Authorize_final_transfer_Response>
                        ) {
                            val mResponse = response.body()
                            if (response.isSuccessful) {
                                if (mResponse!!.status == 200.toString()) {
                                    dialog.hide()
                                    val intent = Intent(
                                        this@ActivityNameEnguiry,
                                        ActivitySuccessfulBankTransfer::class.java
                                    )
                                    intent.putExtra("name", intent.getStringExtra("account_name"))
                                    intent.putExtra("message", mResponse.message)
                                    startActivity(intent)

                                } else if (mResponse.status == 411.toString()) {
                                    dialog.hide()

                                    val dialog3 = Dialog(this@ActivityNameEnguiry)
                                    dialog3.setContentView(R.layout.activity_general_message_toast)
                                    dialog3.findViewById<TextView>(R.id.txt_general_message).text = mResponse.message
                                    dialog3.show()

                                    dialog3.findViewById<Button>(R.id.btn_fail_close).setOnClickListener {
                                        dialog3.hide()
                                        val inss = Intent(this@ActivityNameEnguiry, ActivityHomePage::class.java)
                                        startActivity(inss)
                                    }
                                    /* val intent = Intent(
                                         this@ActivityNameEnguiry,
                                         ActivityFailedBankTransfer::class.java
                                     )
                                     intent.putExtra("status", mResponse.data.status!!.toString())
                                     intent.putExtra("code", mResponse.data.code!!.toString())
                                     intent.putExtra("account_number", mResponse.data.account_number!!.toString())
                                     intent.putExtra("account_bank", mResponse.data.account_bank!!.toString())
                                     intent.putExtra("account_issuer", mResponse.data.account_issuer!!.toString())
                                     intent.putExtra("transaction_id", mResponse.data.transaction_id!!.toString())
                                     intent.putExtra("processing_code", mResponse.data.processing_code!!.toString())
                                     intent.putExtra("amount", mResponse.data.amount!!.toString())
                                     intent.putExtra("r-switch", mResponse.data.`r-switch`!!.toString())
                                     intent.putExtra("desc", mResponse.data.desc!!.toString())
                                     intent.putExtra(
                                         "merchant_id",
                                         mResponse.data.merchant_id!!.toString()
                                     )*/

                                    startActivity(intent)

                                }
                            }
                        }

                    })
            }

        }


    }
}