package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.Window
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.PaymentApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.Model.PaymentData
import com.payswitch.momopos.Responses.PaymentResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityHistoryBinding
import com.payswitch.momopos.databinding.ActivityMobilePaymentBinding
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
import java.util.Date
import java.util.concurrent.TimeUnit
import kotlin.random.Random


class ActivityMobilePayment : AppCompatActivity() {

    lateinit var r_Switch: Spinner
    val db = DB(this)
    val switchs: MutableLiveData<String> by lazy{
        MutableLiveData<String>("Select option")
    }

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    var retrofits = Retrofit.Builder()
        .baseUrl("https://test-mpos.theteller.net/momopos/payment/momo/")
        .client(OkClient.okHttpClientSecond(db)).addConverterFactory(GsonConverterFactory.create()).build();
    val retrofitApi = retrofits.create(PaymentApi::class.java)


    lateinit var _bind: ActivityMobilePaymentBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivityMobilePaymentBinding.inflate(layoutInflater)

        setContentView(bind.root)

        getAllHistory()


        bind.selectNetwork.text = switchs.value


        bind.selectNetwork.setOnClickListener {

            val dialog = BottomSheetDialog(this)
            val viewd = layoutInflater.inflate(R.layout.bottom_shoeet_select_network, null)
            dialog.setContentView(viewd)

            viewd.findViewById<LinearLayout>(R.id.mtn).setOnClickListener {
                dialog.dismiss()
                switchs.value = ""
                switchs.value = "MTN"
                bind.selectNetwork.text = "MTN"
                bind.voucherInWrapper.visibility = View.GONE
                Toast.makeText(this@ActivityMobilePayment, "${switchs.value}", Toast.LENGTH_LONG).show()
            }

            viewd.findViewById<LinearLayout>(R.id.vodafone).setOnClickListener {
                dialog.dismiss()
                switchs.value = ""
                switchs.value = "VDF"
                bind.selectNetwork.text = "Telecel"
                bind.voucherInWrapper.visibility = View.GONE
                Toast.makeText(this@ActivityMobilePayment, "${switchs.value}", Toast.LENGTH_LONG).show()
            }

            viewd.findViewById<LinearLayout>(R.id.at).setOnClickListener {
                dialog.dismiss()
                switchs.value = ""
                switchs.value = "ATL"
                bind.selectNetwork.text = "Airtel/Tigo"
                bind.voucherInWrapper.visibility = View.GONE
                Toast.makeText(this@ActivityMobilePayment, "${switchs.value}", Toast.LENGTH_LONG).show()
            }


            viewd.findViewById<LinearLayout>(R.id.g_money).setOnClickListener {
                dialog.dismiss()
                switchs.value = ""
                switchs.value = "GMY"
                bind.selectNetwork.text = "G-Money"
                bind.voucherInWrapper.visibility = View.VISIBLE
                Toast.makeText(this@ActivityMobilePayment, "${switchs.value}", Toast.LENGTH_LONG).show()
            }

            viewd.findViewById<LinearLayout>(R.id.zeepay).setOnClickListener {
                dialog.dismiss()
                switchs.value = ""
                switchs.value = "ZEEPAY"
                bind.selectNetwork.text = "ZEEPAY"
                bind.voucherInWrapper.visibility = View.GONE
                Toast.makeText(this@ActivityMobilePayment, "${switchs.value}", Toast.LENGTH_LONG).show()
            }

            dialog.show()
        }


        bind.btnArrowBack.setOnClickListener {
            val intent = Intent(this@ActivityMobilePayment, ActivityHomePage::class.java)
            startActivity(intent)
        }

        /* mtn.setOnClickListener {
             switchs.value = ""
             switchs.value = "MTN"
         }

         vodafone.setOnClickListener {
             switchs.value = ""
             switchs.value = "VDF"
         }

         airtel.setOnClickListener {
             switchs.value = ""
             switchs.value = "ATL"
         }

         gmoney.setOnClickListener {
             switchs.value = ""
             switchs.value = "GMY"
         }

         zeepay.setOnClickListener {
             switchs.value = ""
             switchs.value = "ZEEPAY"
         }*/


        /*switchs.observe(this@ActivityMobilePayment, Observer {
            if(it == "MTN"){
                findViewById<LinearLayout>(R.id.mtn).setBackgroundColor(resources.getColor(R.color.ColorBlue))
                findViewById<LinearLayout>(R.id.vodafone).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.airtel).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.zeepay).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney_wrapper).visibility = View.GONE

            }else if(it == "VDF"){

                findViewById<LinearLayout>(R.id.mtn).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.vodafone).setBackgroundColor(resources.getColor(R.color.ColorBlue))
                findViewById<LinearLayout>(R.id.airtel).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.zeepay).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney_wrapper).visibility = View.GONE

            }else if(it == "ATL"){
                findViewById<LinearLayout>(R.id.airtel).setBackgroundColor(resources.getColor(R.color.ColorBlue))
                findViewById<LinearLayout>(R.id.vodafone).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.mtn).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.zeepay).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney_wrapper).visibility = View.GONE

            }else if(it == "GMY"){
                findViewById<LinearLayout>(R.id.gmoney).setBackgroundColor(resources.getColor(R.color.ColorBlue))
                findViewById<LinearLayout>(R.id.vodafone).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.airtel).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.mtn).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.zeepay).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney_wrapper).visibility = View.VISIBLE
            }
            else if(it == "ZEEPAY"){
                findViewById<LinearLayout>(R.id.zeepay).setBackgroundColor(resources.getColor(R.color.ColorBlue))
                findViewById<LinearLayout>(R.id.gmoney).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.vodafone).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.airtel).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.mtn).setBackgroundColor(resources.getColor(R.color.white))
                findViewById<LinearLayout>(R.id.gmoney_wrapper).visibility = View.GONE
            }
        })*/

        //r_Switch = findViewById(R.id.rSwitch) as Spinner
        //rSwitch_text = findViewById(R.id.rSwitch_text) as TextView
        //var selectedSpinner: MutableList<Int> = mutableListOf<Int>()

        /*val r_code_spinners = arrayListOf(
            "Tap here and select Network -->","MTN", "VODAFONE", "AIRTEL/TIGO", "G-MONEY"
            //MTN, 2 to "TGO", 3 to "VDF", 4 to "ATL", 5 to "GMY"
        )*/

        /* r_Switch.adapter = ArrayAdapter(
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
                    txt_voucher.visibility = View.VISIBLE
                    val dialog = Dialog(this@ActivityMobilePayment)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.hide()
                    switchs = "GMY"
                }else if(r_code_spinners[position] == "VODAFONE"){
                    //txt_voucher.visibility = View.VISIBLE
                    txt_voucher.visibility = View.GONE
                    val dialog = Dialog(this@ActivityMobilePayment)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.hide()
                    switchs = "VDF"
                }else if(r_code_spinners[position] == "MTN"){
                    switchs = "MTN"
                    txt_voucher.visibility = View.GONE
                    val dialog = Dialog(this@ActivityMobilePayment)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.hide()
                }else if(r_code_spinners[position] == "AIRTEL/TIGO"){
                    switchs = "ATL"
                    txt_voucher.visibility = View.GONE
                    val dialog = Dialog(this@ActivityMobilePayment)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.hide()
                    //txt_voucher.visibility = View.GONE
                }*//*else if(r_code_spinners[position] == "TIGO"){
                    switchs = "TGO"
                    txt_voucher.visibility = View.GONE
                    val dialog = Dialog(this@ActivityMobilePayment)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.hide()
                    //txt_voucher.visibility = View.GONE
                }*//*else if(r_code_spinners[position] == "Tap here and select Network -->"){
                    switchs = "Tap here and select Network -->"

                    val dialog = Dialog(this@ActivityMobilePayment)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.hide()
                    //txt_voucher.visibility = View.GONE
                }
            }
        }*/

        bind.btnMobilePaymentContinue.setOnClickListener {

            try {
                if(bind.txtMobileNumber.text.toString() == "" || bind.txtMobileNumber.text.toString().length != 10 || bind.txtAmt.text.toString() == "" ){
                    Snackbar.make(it, "Please network and other fields must not be empty", Snackbar.LENGTH_LONG).show()
                }else if(bind.txtPinNumber.text.toString().isNullOrEmpty() && switchs.value == "GMY"){
                    Snackbar.make(it, "Please enter pin", Snackbar.LENGTH_LONG).show()
                }else if(switchs.value == null){
                    Snackbar.make(it, "Please select network", Snackbar.LENGTH_LONG).show()
                }
                else{
                    val dialog = Dialog(this)
                    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                    dialog.setContentView(R.layout.activity_toast_progress_bar)
                    dialog.setCanceledOnTouchOutside(false)
                    dialog.show()

                    val list = Random
                    val rand = list.nextLong(502578965428, 629873159624).toString()

                    var newPaymentData = PaymentData()
                    newPaymentData.amount = bind.txtAmt.text.toString()
                    newPaymentData.rswitch = switchs.value
                    newPaymentData.subscriber_number = bind.txtMobileNumber.text.toString()
                    newPaymentData.voucher_code = bind.txtPinNumber.text.toString()
                    newPaymentData.transaction_id = rand
                    Log.i("mRes", newPaymentData.toString())

                    retrofitApi.makePayment(newPaymentData).enqueue(object : Callback<PaymentResponse>{
                        override fun onFailure(call: Call<PaymentResponse>, t: Throwable) {
                            //mobile_payment_progressBar.visibility = View.INVISIBLE

                            val s = SimpleDateFormat("dd/MM/yyyy") //,hh:mm:ss
                            val format: String = s.format(Date())
                            val timeStamp = format

                            val ss = SimpleDateFormat("hh:mm:ss") //,hh:mm:ss
                            val format_time: String = ss.format(Date())
                            val timeSt = format_time
                            dialog.hide()

                            if(t.message == "timeout"){

                                Toast.makeText(this@ActivityMobilePayment, "Error connecting to server, Please check your internet and try again", Toast.LENGTH_LONG).show()

                                val transHistoryData = TransactionEntity(
                                    fName = db.lstUser[0].APP_USER_FULLNAME,
                                    status = "failed",
                                    code = "error",
                                    reason = "TimeOut",
                                    amount = bind.txtMobileNumber.text.toString(),
                                    processing_code = "error",
                                    transaction_id = rand,
                                    desc = "Transaction processing error could be merchant didnt approved or network error",
                                    subscriber_number = bind.txtMobileNumber.text.toString(),
                                    r_switch = switchs.value,
                                    merchant_id = db.lstUser[0].APP_USER_MERCHANTID,
                                    date = timeStamp,
                                    time = timeSt
                                )

                                GlobalScope.launch(Dispatchers.IO) {
                                    viewModelClass.insertIntoRepo(transHistoryData)
                                }

                                val intent = Intent(
                                    this@ActivityMobilePayment,
                                    ActivityFailedPayment::class.java
                                )
                                intent.putExtra("transaction_id",rand )
                                intent.putExtra("reason", "TimeOut")
                                intent.putExtra("desc", "Transaction processing error could be merchant didnt approved or network error")
                                intent.putExtra("rSwitch", switchs.value)
                                intent.putExtra("merchant_id",db.lstUser[0].APP_USER_MERCHANTID)
                                intent.putExtra("subscriber_number", bind.txtMobileNumber.text.toString())
                                intent.putExtra("status", "failed")
                                intent.putExtra("code", "error")
                                intent.putExtra("amount", bind.txtMobileNumber.text.toString())
                                intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                                intent.putExtra("processing_code","error")
                                intent.putExtra("time", timeSt)
                                startActivity(intent)
                                dialog.hide()

                            }else{
                                Toast.makeText(this@ActivityMobilePayment, "Error Occurred, Please check your internet and try again", Toast.LENGTH_LONG).show()
                            }
                        }
                        override fun onResponse(
                            call: Call<PaymentResponse>,
                            response: Response<PaymentResponse>
                        ) {
                            val mResponse = response.body()
                            Log.i("ress", mResponse.toString())
                            if (response.isSuccessful){
                                //mobile_payment_progressBar.visibility = View.INVISIBLE
                                dialog.hide()
                                //Toast.makeText(this@ActivityMobilePayment, response.body().toString(), Toast.LENGTH_LONG).show()
                                if(mResponse!!.status!!.toString() == 201.toString() &&
                                    mResponse.data.percentage != null){
                                    dialog.hide()
                                    val intent = Intent(this@ActivityMobilePayment, ActivityWithCharges :: class.java).apply {
                                        this.putExtra("rswitch", switchs.value)
                                        this.putExtra("message", mResponse.message)
                                        this.putExtra("subscriber_number", bind.txtMobileNumber.text.toString())
                                        this.putExtra("percentage", mResponse.data.percentage)
                                        this.putExtra("amounts", mResponse.data.amount)
                                        this.putExtra("refrenceNumber", mResponse.data.reference_id)
                                        this.putExtra("voucher", bind.txtVoucher.toString())
                                        this.putExtra("transaction_id", rand.toString())
                                    }
                                    startActivity(intent)
                                }else if(mResponse!!.status!!.toString() == 201.toString() && mResponse.data.percentage == null){
                                    dialog.hide()
                                    val intent = Intent(this@ActivityMobilePayment, ActivityWithCharges :: class.java).apply {
                                        this.putExtra("rswitch", switchs.value)
                                        this.putExtra("message", mResponse.message)
                                        this.putExtra("percentage", "0.00")
                                        this.putExtra("subscriber_number", bind.txtMobileNumber.text.toString())
                                        this.putExtra("amounts", mResponse.data.amount)
                                        this.putExtra("refrenceNumber", mResponse.data.reference_id)
                                        this.putExtra("voucher", bind.txtVoucher.toString())
                                        this.putExtra("transaction_id", rand.toString())
                                    }
                                    startActivity(intent)
                                }
                            }
                        }
                    })
                }

            }catch (e:Exception){}
        }
    }

    fun getAllHistory(){
        val dbHelper = HistoryDbHelper(this)
        dbHelper.allHistory.forEach {
            Log.d("history", it.toString())
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}

