package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.MobileTransferVerificationApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.MobileTransferVerificationData
import com.payswitch.momopos.Responses.MobileTransferResponseFinal
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityVerifyMobileTransferBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import org.w3c.dom.Text
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityVerifyMobileTransfer : AppCompatActivity() {

    val db = DB(this)

    private val retrofitt = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApii = retrofitt.create(MobileTransferVerificationApi::class.java)


    lateinit var _bind: ActivityVerifyMobileTransferBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityVerifyMobileTransferBinding.inflate(layoutInflater)

        setContentView(R.layout.activity_verify_mobile_transfer)




        bind.veryTransferBtn.setOnClickListener {
            verifyTrans()
        }

    }

        fun verifyTrans(){
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
        val newMobileTransferVerificationData = MobileTransferVerificationData()
        newMobileTransferVerificationData.authorized_code =
            bind.mobileTransferVeryCode.text.toString()
        newMobileTransferVerificationData.authorized_key =
            intent.getStringExtra("authorized_key")
        newMobileTransferVerificationData.reference_id = intent.getStringExtra("reference_id")
        newMobileTransferVerificationData.transfer_type = intent.getStringExtra("transfer_type")
        retrofitApii.verifyMobileTransfer(newMobileTransferVerificationData)
            .enqueue(object : Callback<MobileTransferResponseFinal> {
                override fun onFailure(call: Call<MobileTransferResponseFinal>, t: Throwable) {
                    dialog.hide()
                    Toast.makeText(
                        this@ActivityVerifyMobileTransfer,
                        t.message,
                        Toast.LENGTH_LONG
                    ).show()
                }

                override fun onResponse(
                    call: Call<MobileTransferResponseFinal>,
                    response: Response<MobileTransferResponseFinal>
                ) {
                    val mResponse = response.body()
                    //Toast.makeText(this@ActivityVerifyMobileTransfer, mResponse.toString(), Toast.LENGTH_LONG).show()
                    if (response.isSuccessful) {
                        if (mResponse!!.status == 200.toString()) {
                            dialog.hide()
                            val dias = Dialog(this@ActivityVerifyMobileTransfer)
                            dias.setContentView(R.layout.activity_buy_air_time_success_layout)
                            dias.findViewById<TextView>(R.id.airtime_successs).text = mResponse.message
                            dias.show()

                            dias.findViewById<TextView>(R.id.btn_buy_close).setOnClickListener {
                                val innnt = Intent(
                                    this@ActivityVerifyMobileTransfer,
                                    ActivityHomePage::class.java
                                )
                                startActivity(innnt)
                            }
                        } else if (mResponse!!.status == 411.toString()){
                            dialog.hide()
                            val dia = Dialog(this@ActivityVerifyMobileTransfer)
                            dia.setContentView(R.layout.activity_general_message_toast)
                            dia.findViewById<TextView>(R.id.txt_general_message).text = mResponse.message
                            dia.show()

                            dia.findViewById<TextView>(R.id.btn_fail_close).setOnClickListener {
                                val innnt = Intent(
                                    this@ActivityVerifyMobileTransfer,
                                    ActivityHomePage::class.java
                                )
                                startActivity(innnt)
                                dia.hide()
                            }
                        }
                    }else {
                        dialog.hide()
                        val diaa = Dialog(this@ActivityVerifyMobileTransfer)
                        diaa.setContentView(R.layout.activity_general_message_toast)
                        diaa.findViewById<TextView>(R.id.txt_general_message).text = mResponse?.message
                        diaa.show()

                        diaa.findViewById<TextView>(R.id.btn_fail_close).setOnClickListener {
                            val innnt = Intent(
                                this@ActivityVerifyMobileTransfer,
                                ActivityHomePage::class.java
                            )
                            startActivity(innnt)
                            diaa.hide()
                        }
                    }
                }

            })

    }
}