package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Window
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.payswitch.momopos.Api.PaymentApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.FinalPaymentData
import com.payswitch.momopos.Responses.FinalPaymentResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.checkStatus.CheckPaymentStatus
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityWithChargesBinding
import com.payswitch.momopos.room.entity.TransactionEntity
import com.payswitch.momopos.singleton.OkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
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

class ActivityWithNoCharges : AppCompatActivity() {
    val db = DB(this)


    val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/payment/momo/")
            .client(OkClient.okHttpClientSecond(db)).addConverterFactory(GsonConverterFactory.create()).build()

    val retrofitApi = retrofit.create(PaymentApi::class.java)

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    lateinit var _bind: ActivityWithChargesBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActivityWithChargesBinding.inflate(layoutInflater)

        setContentView(bind.root)


        val rSwitch = intent.getStringExtra("rswitch")
        val message = intent.getStringExtra("message")
        val subscriber_number = intent.getStringExtra("subscriber_number")
        val amount = intent.getStringExtra("amounts")
        val reference = intent.getStringExtra("refrenceNumber")
        val voucher_code = intent.getStringExtra("voucher")

        val surgeCharge = intent.getStringExtra("percentage") ?: "0:00"

        bind.apply {

            txtChargess.text =
                "You are about to receive GHS $amount From $subscriber_number, the customer will be charged GHS ${surgeCharge}"

            btnCancelPayment.setOnClickListener {
                val intent = Intent(this@ActivityWithNoCharges, ActivityHomePage::class.java)
                startActivity(intent)
            }

            btnConfirmMobilePaymentWithCharges.setOnClickListener {
                Toast.makeText(this@ActivityWithNoCharges, "Hello", Toast.LENGTH_LONG).show()
                //progressBar_payment_with_charges_confirmation.visibility = View.VISIBLE
                val dialog = Dialog(this@ActivityWithNoCharges)
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dialog.setContentView(R.layout.activity_toast_progress_bar)
                dialog.setCanceledOnTouchOutside(false)
                dialog.show()

                val newFinalPaymentData = FinalPaymentData()
                newFinalPaymentData.amount = amount.toString()
                newFinalPaymentData.reference_id = reference

                retrofitApi.finalPayment(newFinalPaymentData).enqueue(object :
                    Callback<FinalPaymentResponse> {
                    override fun onFailure(call: Call<FinalPaymentResponse>, t: Throwable) {
                        //progressBar_payment_with_charges_confirmation.visibility = View.GONE
                        dialog.hide()
                        Toast.makeText(this@ActivityWithNoCharges, t.message.toString(),Toast.LENGTH_LONG).show()
                    }

                    override fun onResponse(
                        call: Call<FinalPaymentResponse>,
                        response: Response<FinalPaymentResponse>
                    ) {
                        val mResponse = response.body()
                        /*Toast.makeText(
                            this@ActivityWithCharges,
                            response.body().toString(),
                            Toast.LENGTH_LONG
                        ).show()*/
                        Log.i("loggings", mResponse.toString())
                        if (response.isSuccessful) {
                            //progressBar_payment_with_charges_confirmation.visibility = View.GONE
                            //Toast.makeText(this@ActivityWithCharges, "Please Wait..", Toast.LENGTH_LONG).show()
                            val s = SimpleDateFormat("dd/MM/yyyy") //,hh:mm:ss
                            val format: String = s.format(Date())
                            val timeStamp = format

                            val ss = SimpleDateFormat("hh:mm:ss") //,hh:mm:ss
                            val format_time: String = ss.format(Date())
                            val timeSt = format_time

                            when(mResponse!!.status!!){
                                200.toString() -> {
                                    Log.i("loggings", mResponse.toString())
                                    dialog.hide()
                                    val intent = Intent(
                                        this@ActivityWithNoCharges,
                                        ActivitySuccessfulPayment::class.java
                                    )

                                    val transHistoryData = TransactionEntity(
                                        fName = db.lstUser[0].APP_USER_FULLNAME,
                                        status =mResponse.data.status,
                                        code = mResponse.data.code,
                                        reason = mResponse.data.reason,
                                        amount = getActualAmount(mResponse.data.amount!!.toInt()),
                                        processing_code = mResponse.data.processing_code,
                                        transaction_id = mResponse.data!!.transaction_id,
                                        desc = mResponse.data.desc,
                                        subscriber_number = mResponse.data.subscriber_number,
                                        r_switch = mResponse.data.`r-switch`,
                                        merchant_id = mResponse.data.merchant_id,
                                        date = timeStamp,
                                        time = timeSt
                                    )

                                    GlobalScope.launch(Dispatchers.IO) {
                                        viewModelClass.insertIntoRepo(transHistoryData)
                                    }

                                    intent.putExtra("transaction_id", mResponse.data.transaction_id)
                                    intent.putExtra("reason", mResponse.data.reason)
                                    intent.putExtra("desc", mResponse.data.desc)
                                    intent.putExtra("rSwitch", mResponse.data.`r-switch`)
                                    intent.putExtra("merchant_id", mResponse.data.merchant_id)
                                    intent.putExtra("subscriber_number", subscriber_number)
                                    intent.putExtra("status", mResponse.data.status)
                                    intent.putExtra("code", mResponse.data.code)
                                    intent.putExtra("amount", amount)
                                    intent.putExtra("processing_code", mResponse.data.processing_code)
                                    intent.putExtra("time", timeSt)
                                    intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                                    intent.putExtra("datte", timeStamp)
                                    startActivity(intent)
                                    dialog.hide()

                                }
                                411.toString() -> {
                                    Log.i("loggings", mResponse.toString())
                                    val transHistoryData = TransactionEntity(
                                        fName = db.lstUser[0].APP_USER_FULLNAME,
                                        status =mResponse.data.status,
                                        code = mResponse.data.code,
                                        reason = mResponse.data.reason,
                                        amount = getActualAmount(mResponse.data.amount!!.toInt()),
                                        processing_code = mResponse.data.processing_code,
                                        transaction_id = mResponse.data!!.transaction_id,
                                        desc = mResponse.data.desc,
                                        subscriber_number = mResponse.data.subscriber_number,
                                        r_switch = mResponse.data.`r-switch`,
                                        merchant_id = mResponse.data.merchant_id,
                                        date = timeStamp,
                                        time = timeSt
                                    )

                                    GlobalScope.launch(Dispatchers.IO) {
                                        viewModelClass.insertIntoRepo(transHistoryData)
                                    }

                                    val intent = Intent(this@ActivityWithNoCharges, ActivityFailedPayment::class.java)
                                    intent.putExtra("transaction_id", mResponse.data.transaction_id)
                                    intent.putExtra("reason", mResponse.data.reason)
                                    intent.putExtra("desc", mResponse.data.desc)
                                    intent.putExtra("rSwitch", mResponse.data.`r-switch`)
                                    intent.putExtra("merchant_id", mResponse.data.merchant_id)
                                    intent.putExtra("subscriber_number", subscriber_number)
                                    intent.putExtra("status", mResponse.data.status)
                                    intent.putExtra("code", mResponse.data.code)
                                    intent.putExtra("amount", amount)
                                    intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                                    intent.putExtra("processing_code", mResponse.data.processing_code)
                                    intent.putExtra("time", timeSt)
                                    intent.putExtra("datte", timeStamp)
                                    startActivity(intent)
                                    dialog.hide()

                                }
                                500.toString()-> {
                                    Log.i("loggings", mResponse.toString())
                                    val transHistoryData = TransactionEntity(
                                        fName = db.lstUser[0].APP_USER_FULLNAME,
                                        status =mResponse.data.status,
                                        code = mResponse.data.code,
                                        reason = mResponse.data.reason,
                                        amount = getActualAmount(mResponse.data.amount!!.toInt()),
                                        processing_code = mResponse.data.processing_code,
                                        transaction_id = mResponse.data!!.transaction_id,
                                        desc = mResponse.data.desc,
                                        subscriber_number = mResponse.data.subscriber_number,
                                        r_switch = mResponse.data.`r-switch`,
                                        merchant_id = mResponse.data.merchant_id,
                                        date = timeStamp,
                                        time = timeSt
                                    )

                                    GlobalScope.launch(Dispatchers.IO) {
                                        viewModelClass.insertIntoRepo(transHistoryData)
                                    }

                                    val intent = Intent(this@ActivityWithNoCharges, ActivityFailedPayment::class.java)
                                    intent.putExtra("transaction_id", mResponse.data.transaction_id)
                                    intent.putExtra("reason", mResponse.data.reason)
                                    intent.putExtra("desc", mResponse.data.desc)
                                    intent.putExtra("rSwitch", mResponse.data.`r-switch`)
                                    intent.putExtra("merchant_id", mResponse.data.merchant_id)
                                    intent.putExtra("subscriber_number", subscriber_number)
                                    intent.putExtra("status", mResponse.data.status)
                                    intent.putExtra("code", mResponse.data.code)
                                    intent.putExtra("amount", amount)
                                    intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                                    intent.putExtra("processing_code", mResponse.data.processing_code)
                                    intent.putExtra("time", timeSt)
                                    intent.putExtra("datte", timeStamp)
                                    startActivity(intent)
                                    dialog.hide()
                                }
                                else->{
                                    Log.i("loggings", mResponse.toString())
                                    CheckPaymentStatus(this@ActivityWithNoCharges, mResponse.data!!.transaction_id!!)
                                }
                            }
                        }
                    }
                })
            }
        }



    }

    fun getActualAmount(amount: Number): String {
        var amt = amount.toDouble() / 100
        return amt.toString()
    }
}