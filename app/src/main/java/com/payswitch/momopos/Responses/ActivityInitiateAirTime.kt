package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.BuyAirtTimeApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.Model.BuyAirTimeData
import com.payswitch.momopos.Responses.BuyAirtimeResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityIncludeBuyAirtimeLayoutBinding
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class ActivityInitiateAirTime : AppCompatActivity() {
    lateinit var r_Switch: Spinner
    lateinit var rSwitch_text: TextView
    val baseUrl = "https://test-mpos.theteller.net/"
    val db = DB(this)
    lateinit var historyDbHelper: HistoryDbHelper
    var myBalance: String = ""
    var switch: String = ""

    var okHttpClient = OkHttpClient.Builder()
        .connectTimeout(1, TimeUnit.MINUTES)
        .readTimeout(40, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request: Request =
                chain.request().newBuilder().addHeader(
                        "User-Agent", "com.payswitch.androidiosmpos"
                    )
                    .addHeader("Content-Type", "application/json")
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
    private val retrofitt = Retrofit.Builder().baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApii = retrofitt.create(BuyAirtTimeApi::class.java)


    lateinit var _bind: ActivityIncludeBuyAirtimeLayoutBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityIncludeBuyAirtimeLayoutBinding.inflate(layoutInflater)

        setContentView(bind.root)

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)


        r_Switch = findViewById(R.id.rSwitch) as Spinner
        rSwitch_text = findViewById(R.id.rSwitch_text) as TextView
        var selectedSpinner: MutableList<Int> = mutableListOf<Int>()
        val r_code_spinners = arrayListOf(
            "Select Preferred Network -->", "MTN", "TIGO", "VODAFONE", "AIRTEL", "G-MONEY"
            //MTN, 2 to "TGO", 3 to "VDF", 4 to "ATL", 5 to "GMY"
        )

        r_Switch.adapter = ArrayAdapter(
            this,
            R.layout.support_simple_spinner_dropdown_item,
            r_code_spinners
        )

        r_Switch.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onNothingSelected(parent: AdapterView<*>?) {
                rSwitch_text.text = "Select Network"
            }

            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                rSwitch_text.text = r_code_spinners[position]
                selectedSpinner.removeAll(selectedSpinner)
                selectedSpinner.add(r_code_spinners[position].length)

                if (r_code_spinners[position] == "G-MONEY") {
                    switch = "GMY"
                } else if (r_code_spinners[position] == "VODAFONE") {
                    switch = "VDF"
                } else if (r_code_spinners[position] == "MTN") {
                    switch = "MTN"
                } else if (r_code_spinners[position] == "AIRTEL") {
                    switch = "ATL"
                } else if (r_code_spinners[position] == "TIGO") {
                    switch = "TGO"
                } else if (r_code_spinners[position] == "SELECT PREFERRED NETWORK -->") {
                    switch = "SELECT PREFERRED NETWORK -->"
                }
            }
        }
        bind.btnMobileInitiateCancel.setOnClickListener {
            val intent_s = Intent(this, ActivityHomePage::class.java)
            startActivity(intent_s)
        }
        bind.btnMobileInitiatePay.setOnClickListener {
            dialog.show()
            when {
                bind.txxtMobileNumber.text.toString() == "" || bind.txxtMobileNumber.text.toString().length != 10 -> {
                    // mobile_payment_progressBar.visibility = View.INVISIBLE
                    Toast.makeText(this, "Check the phone number, Try again", Toast.LENGTH_LONG)
                        .show()
                    dialog.hide()

                }
                bind.txxtAmt.text.toString() == "" -> {
                    //mobile_payment_progressBar.visibility = View.INVISIBLE
                    dialog.hide()
                    Toast.makeText(this, "Enter the amount", Toast.LENGTH_LONG).show()
                }
                switch == "SELECT PREFERRED NETWORK -->" -> {
                    //mobile_payment_progressBar.visibility = View.INVISIBLE

                    dialog.hide()
                    Toast.makeText(this, "Wrong Network", Toast.LENGTH_LONG).show()
                }
                switch == "VDF" && bind.txtVoucher.text.toString() == "" -> {
                    //mobile_payment_progressBar.visibility = View.INVISIBLE
                    dialog.hide()
                    Toast.makeText(this, "Enter the voucher / pin code", Toast.LENGTH_LONG).show()
                }
                switch == "GMY" && bind.txtVoucher.text.toString() == "" -> {
                    //mobile_payment_progressBar.visibility = View.INVISIBLE
                    dialog.hide()
                    Toast.makeText(this, "Enter the voucher / pin code", Toast.LENGTH_LONG).show()
                }
                bind.txxtMobileNumber.text.toString() != "" && bind.txxtAmt.text.toString() != "" && switch != "" -> {
                    val list = Random
                    val newBuyAirTimeData = BuyAirTimeData()
                    newBuyAirTimeData.amount = bind.txxtAmt.text.toString()
                    newBuyAirTimeData.rswitch = switch
                    newBuyAirTimeData.subscriber_number = bind.txxtMobileNumber.text.toString()
                    newBuyAirTimeData.transaction_id =
                        list.nextLong(234567890345, 667895467893).toString()

                    Toast.makeText(this, newBuyAirTimeData.toString(), Toast.LENGTH_LONG).show()

                    retrofitApii.buyAirTime(newBuyAirTimeData)
                        .enqueue(object : Callback<BuyAirtimeResponse> {
                            override fun onFailure(call: Call<BuyAirtimeResponse>, t: Throwable) {
                                dialog.hide()
                                Toast.makeText(
                                        this@ActivityInitiateAirTime,
                                        t.message,
                                        Toast.LENGTH_LONG
                                    )
                                    .show()
                            }

                            override fun onResponse(
                                call: Call<BuyAirtimeResponse>,
                                response: Response<BuyAirtimeResponse>
                            ) {
                                var mResponse = response.body()
                                Toast.makeText(
                                    this@ActivityInitiateAirTime,
                                    mResponse?.toString(),
                                    Toast.LENGTH_LONG
                                ).show()
                                if (response.isSuccessful) {
                                    if (mResponse!!.status == 201.toString()) {
                                        dialog.hide()
                                        val d = Intent(this@ActivityInitiateAirTime, ActivityFinalProcessingAirtime::class.java)
                                        d.putExtra("reference_id", mResponse.data.reference_id)
                                        d.putExtra("amount", mResponse.data.amount)
                                        startActivity(d)

                                    } else if (mResponse.status == 411.toString()) {
                                        dialog.hide()
                                        val dia = Dialog(this@ActivityInitiateAirTime)
                                        dia.setContentView(R.layout.activity_general_message_toast)
                                        dia.findViewById<TextView>(R.id.txt_general_message).text = mResponse.message
                                        dia.show()

                                        dia.findViewById<TextView>(R.id.btn_fail_close).setOnClickListener {
                                            dia.hide()
                                        }
                                    }
                                }
                            }

                        })
                }
            }
        }
    }
}