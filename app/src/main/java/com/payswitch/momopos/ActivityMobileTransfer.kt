package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.MobileTransferApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.Model.MobiletransferData
import com.payswitch.momopos.Responses.MobileTransferResponse
import com.payswitch.momopos.databinding.ActivityHistoryBinding
import com.payswitch.momopos.databinding.ActivityMobileTransferBinding
import com.payswitch.momopos.singleton.OkClient
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class ActivityMobileTransfer : AppCompatActivity() {
    lateinit var r_Switch: Spinner
    lateinit var rSwitch_text: TextView
    val db =  DB(this)
    lateinit var historyDbHelper: HistoryDbHelper
    var myBalance: String = ""
    var switch:String=""

    private val retrofitt = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
        .client(OkClient.okHttpClientSecond(db))
        .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApii = retrofitt.create(MobileTransferApi::class.java)


    lateinit var _bind: ActivityMobileTransferBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityMobileTransferBinding.inflate(layoutInflater)

        setContentView(bind.root)

        GlobalScope.launch {
            delay(1000)
            checkForUserPinCode()
        }

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_toast_progress_bar)
        dialog.setCanceledOnTouchOutside(false)


        r_Switch = findViewById(R.id.rSwitch) as Spinner
        rSwitch_text = findViewById(R.id.rSwitch_text) as TextView
        var selectedSpinner: MutableList<Int> = mutableListOf<Int>()
        val r_code_spinners = arrayListOf(
            "TAP HERE AND SELECT NETWORK -->","MTN", "TIGO", "VODAFONE", "AIRTEL", "G-MONEY"
            //MTN, 2 to "TGO", 3 to "VDF", 4 to "ATL", 5 to "GMY"
        )

        r_Switch.adapter = ArrayAdapter(
            this,
            R.layout.activity_spinner_textview_list_item,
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

                if(r_code_spinners[position] == "G-MONEY"){
                    switch = "GMY"
                }else if(r_code_spinners[position] == "VODAFONE"){
                    switch = "VDF"
                }else if(r_code_spinners[position] == "MTN"){
                    switch = "MTN"
                }else if(r_code_spinners[position] == "AIRTEL"){
                    switch = "ATL"
                }else if(r_code_spinners[position] == "TIGO"){
                    switch = "TGO"
                }else if(r_code_spinners[position] == "TAP HERE AND SELECT NETWORK -->"){
                    switch = "TAP HERE AND SELECT NETWORK -->"
                }
            }
        }
        bind.btnMobileTransferContinue.setOnClickListener {
            dialog.show()
            val list = Random
            val newMobiletransferData = MobiletransferData()
            newMobiletransferData.amount = bind.txxtAmt.text.toString()
            newMobiletransferData.pin = bind.txxtPinNumber.text.toString()
            newMobiletransferData.rswitch = switch
            newMobiletransferData.recipient_mobile_number = bind.txxtMobileNumber.text.toString()
            newMobiletransferData.transaction_id = list.nextLong(234567890345, 667895467893).toString()
            newMobiletransferData.transfer_type = "momo"

            //Toast.makeText(this, newMobiletransferData.toString(), Toast.LENGTH_LONG).show()

            retrofitApii.mobileTransfer(newMobiletransferData).enqueue(object: Callback<MobileTransferResponse>{
                override fun onFailure(call: Call<MobileTransferResponse>, t: Throwable) {
                    dialog.hide()
                    Toast.makeText(this@ActivityMobileTransfer, t.message, Toast.LENGTH_LONG).show()
                }

                override fun onResponse(
                    call: Call<MobileTransferResponse>,
                    response: Response<MobileTransferResponse>
                ) {
                    var mResponse = response.body()
                    if(response.isSuccessful){
                        if(mResponse!!.status == 201.toString()){
                            dialog.hide()
                            val inn = Intent(this@ActivityMobileTransfer, ActivityVerifyMobileTransfer::class.java)
                            inn.putExtra("transfer_type",mResponse.data.transfer_type)
                            inn.putExtra("reference_id", mResponse.data.reference_id)
                            inn.putExtra("authorized_key",mResponse.data.authorized_key)
                            startActivity(inn)


                        }else if(mResponse!!.status == 411.toString()){
                            dialog.hide()
                            val dia = Dialog(this@ActivityMobileTransfer)
                            dia.setContentView(R.layout.activity_general_message_toast)
                            dia.findViewById<TextView>(R.id.txt_general_message).text = mResponse.message
                            dia.show()

                            dia.findViewById<Button>(R.id.btn_fail_close).setOnClickListener {
                                dia.hide()
                            }
                        }
                    }
                }

            })
        }
    }

    fun checkForUserPinCode(){
        val db = DB(this)
        val pin = db.lstUser[0].APP_USER_PIN!!.toString()
        if(pin == "1"){

        }else{
            val intent = Intent(this, ActivitySetPinCode::class.java)
            startActivity(intent)
        }
    }

}