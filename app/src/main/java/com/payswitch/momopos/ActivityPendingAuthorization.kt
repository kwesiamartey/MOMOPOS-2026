package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.BankTransferProcessingApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.BankTransferProcessData
import com.payswitch.momopos.Responses.BankTransferProcessingResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityPendingAuthorizationBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityPendingAuthorization : AppCompatActivity() {
    val db = DB(this)

    private val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(BankTransferProcessingApi::class.java)


    lateinit var _bind: ActivityPendingAuthorizationBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivityPendingAuthorizationBinding.inflate(layoutInflater)

        setContentView(bind.root)


        val dialog = Dialog(this)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)


        bind.apply {

            txtTransferType.text = "Type of Transfer: " + intent.getStringExtra("bank_initails")
            txtBankAccountNumber.text = "Account Number: " + intent.getStringExtra("account_number")
            txtBankType.text = "Selected Bank: " + intent.getStringExtra("bank")
            txtTransferAmount.text = "Amount GHS: " + intent.getStringExtra("amount")

            btnMobileInitiateCanel.setOnClickListener {
                val intent = Intent(this@ActivityPendingAuthorization, ActivityHomePage::class.java)
                startActivity(intent)
            }
            btnMobileInitiateProceed.setOnClickListener {
                dialog.show()
                val newBankTransferProcessData = BankTransferProcessData()
                newBankTransferProcessData.authorized_code =
                    bankTransferVerificationCode.text.toString()
                newBankTransferProcessData.authorized_key = intent.getStringExtra("authorized_key")
                newBankTransferProcessData.transfer_type = intent.getStringExtra("transfer_type")
                newBankTransferProcessData.reference_id = intent.getStringExtra("reference_id")

                // Toast.makeText(this, newBankTransferProcessData.toString(), Toast.LENGTH_LONG).show()


                retrofitApi.bankTransferPending(newBankTransferProcessData)
                    .enqueue(object : Callback<BankTransferProcessingResponse> {
                        override fun onFailure(
                            call: Call<BankTransferProcessingResponse>,
                            t: Throwable,
                        ) {
                            dialog.hide()
                            Toast.makeText(
                                this@ActivityPendingAuthorization,
                                t.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        override fun onResponse(
                            call: Call<BankTransferProcessingResponse>,
                            response: Response<BankTransferProcessingResponse>,
                        ) {
                            val mResponse = response.body()
                            if (response.isSuccessful) {
                                if (mResponse!!.status == 200.toString()) {
                                    dialog.hide()
                                    val intent = Intent(
                                        this@ActivityPendingAuthorization,
                                        ActivityNameEnguiry::class.java
                                    )
                                    intent.putExtra("status", mResponse.data.status)
                                    intent.putExtra("code", mResponse.data.code)
                                    intent.putExtra("reference_id", mResponse.data.reference_id)
                                    intent.putExtra("account_name", mResponse.data.account_name)
                                    intent.putExtra("reason", mResponse.data.reason)
                                    startActivity(intent)
                                } else {
                                    dialog.hide()
                                    val dialog3 = Dialog(this@ActivityPendingAuthorization)
                                    dialog3.setContentView(R.layout.activity_general_message_toast)
                                    dialog3.findViewById<TextView>(R.id.txt_general_message).text =
                                        mResponse.message
                                    dialog3.show()

                                    dialog3.findViewById<Button>(R.id.btn_fail_close)
                                        .setOnClickListener {
                                            dialog3.hide()
                                            val inss = Intent(
                                                this@ActivityPendingAuthorization,
                                                ActivityHomePage::class.java
                                            )
                                            startActivity(inss)
                                        }

                                }
                            }

                        }

                    })
            }
        }
    }
}