package com.payswitch.momopos

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.DialogInterface
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.Window
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.transition.Visibility
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.*
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.DBHelper.SettlementDBHelper
import com.payswitch.momopos.Model.AppVersionData
import com.payswitch.momopos.Model.CompareDeviceData
import com.payswitch.momopos.Model.UnbindData
import com.payswitch.momopos.PrinterClass.BluetoothDeviceList
import com.payswitch.momopos.Responses.*
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityHomePageBinding
import com.payswitch.momopos.singleton.OkClient
import com.payswitch.momopos.ui.HomeActivity
import com.payswitch.momopos.userProfile.UserProfile
import kotlinx.coroutines.*
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit



class ActivityHomePage : AppCompatActivity(), SearchView.OnQueryTextListener {

    val db = DB(this)
    val historyDbHelper = HistoryDbHelper(this)
    var appVersion = "2.0.0"
    var myBalance: String = ""
    var txxt_balance:String = ""
    lateinit var r_Switch: Spinner
    lateinit var rSwitch_text: TextView
    var switch: String = ""

    val settle = SettlementDBHelper(this)

    val scope = CoroutineScope(Dispatchers.IO+CoroutineName("Scope"))

    var notificationMsg:String?=null

    private val retrofit_1 = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/account/")
            .client(OkClient.okHttpClientSecond(db) )
            .addConverterFactory(GsonConverterFactory.create()).build()

    private val retrofitApii = retrofit_1.create(BalanceApi::class.java)

    private val retrofit =
             Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/transaction/sales/")
            .client(OkClient.okHttpClientSecond(db) )
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val retrofitApi = retrofit.create(TodaySalesApi::class.java)

    private val retrofit_2 =
             Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
            .client(OkClient.okHttpClientSecond(db) )
            .addConverterFactory(GsonConverterFactory.create()).build()

    private val retrofitApi_2 = retrofit_2.create(UnbindDeviceApi::class.java)
    private val retrofit_3 = retrofit_2.create(GetNotificationMessagesApi::class.java)

    lateinit var binding:ActivityHomePageBinding

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomePageBinding.inflate(layoutInflater)

        setContentView(binding.root)

       try {
           //binding.transOverDiff.ss.visibility = View.GONE
           //binding.transOverDiff.ff.visibility = View.GONE
       }catch (e:Exception){}

        checkAppVersion()

        val s = SimpleDateFormat("dd/MM/yyyy")
        val format: String = s.format(Date())
        val timeStamp = format

        viewModelClass.getTransactionsData.observe(this, androidx.lifecycle.Observer { me ->
            val prefixes = listOf("D", "F", "f", "d")

            val status = me.filter {
                prefixes.any { prefix -> it.status?.startsWith(prefix, ignoreCase = true) == true } &&
                        it.date == timeStamp
            }
            try {
                binding.transOverDiff.txtFailed.text = status.size.toString()
            }catch (e:Exception){}

            val stat = me.filter {
                it.status!!.startsWith("A", ignoreCase = true) && it.date == timeStamp
            }

            runOnUiThread {
                binding.transOverDiff.txtSuccess.text = stat.size.toString()
            }
        })

        db.lstUser.forEach {
            val thiss:View = findViewById(R.id.top_header)
            //Snackbar.make(thiss, "Welcome ${it.APP_USER_FULLNAME} !!", Snackbar.LENGTH_LONG).show()
            Log.i("info", "${settle.allSettlement}")

            val userProfile = UserProfile(
                it.APP_USER_FULLNAME,
                it.APP_USER_PHONE,
                it.APP_USER_MERCHANTID
            )
            binding.profile = userProfile
        }

        GlobalScope.launch(Dispatchers.IO) {
            delay(1000)
            checkIfUserExists()
            todaySales_accountBalance()
           // getNotifcationMessage()
        }

        binding.servicesList.btnMobilePayments.setOnClickListener {
            //Snackbar.make(binding.todaysSalesAmt, "Kindly reach out to our support team to have this activated for you.", Snackbar.LENGTH_LONG).show()
            val i = Intent(this, ActivityMobilePayment::class.java)
            startActivity(i)
        }
        binding.servicesList.btnSettle.setOnClickListener {
            Snackbar.make(binding.todaysSalesAmt, "Kindly reach out to our support team to have this activated for you.", Snackbar.LENGTH_LONG).show()
            /*val settle_intent = Intent(this, ActivitySettlement::class.java)
            startActivity(settle_intent)*/
        }
        binding.servicesList.btnCardTransfer.setOnClickListener {
            Snackbar.make(binding.todaysSalesAmt, "Kindly reach out to our support team to have this activated for you.", Snackbar.LENGTH_LONG).show()
           /* val settle_intent = Intent(this, CardReader::class.java)
            startActivity(settle_intent)*/
        }
        binding.servicesList.btnTransfer.setOnClickListener {
            Snackbar.make(binding.todaysSalesAmt, "Kindly reach out to our support team to have this activated for you.", Snackbar.LENGTH_LONG).show()
           /* val dialog = Dialog(this)
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.activity_select_transfer_type)
            dialog.window!!
            dialog.show()

            dialog.findViewById<TextView>(R.id.txt_to_bank_transfer).setOnClickListener {
                val tranfer_intent = Intent(this, ActivityTransferMoney::class.java)
                startActivity(tranfer_intent)
                dialog.hide()
            }
            dialog.findViewById<TextView>(R.id.txt_to_mobile).setOnClickListener {
                val tranfer_intent = Intent(this, ActivityMobileTransfer::class.java)
                startActivity(tranfer_intent)
                dialog.hide()
            }*/
        }
        binding.swpieRefresh.setOnRefreshListener {

            GlobalScope.launch {
                checkIfUserExists()
                todaySales_accountBalance()
                getbalance()

                try {
                    runOnUiThread {
                        binding.swpieRefresh.isRefreshing = false
                    }
                }catch (e:Exception){

                }
            }
        }
        binding.bottomIcons.navHome.setOnClickListener {
            val update_pin_intent = Intent(this@ActivityHomePage, ActivityHomePage::class.java)
            startActivity(update_pin_intent)
        }
        binding.bottomIcons.navTransaction.setOnClickListener {
            val update_pin_intent = Intent(this@ActivityHomePage, ActivityHistory::class.java)
            startActivity(update_pin_intent)
        }
        binding.bottomIcons.navAnalytics.setOnClickListener {
            //this.supportFragmentManager.beginTransaction().replace(android.R.id.content, DailySalesBarChart()).commit()

            val intent = Intent(this@ActivityHomePage, DailySalesBarChart::class.java)
            startActivity(intent)

            /*val alertDialog = AlertDialog.Builder(this)
            alertDialog.setMessage("Are you sure you want to logout")
            alertDialog.setNegativeButton("Cancel"){_,_->

            }
            alertDialog.setPositiveButton("Continue"){_,_->
                DB(this).updateDelete()
                    .apply {
                        Toast.makeText(this@ActivityHomePage, "Logged out", Toast.LENGTH_LONG).show()
                        finishAffinity()
                    }

            }.show()*/
        }

        binding.menu.setOnClickListener {

        }
    }

    suspend fun checkIfUserExists() {
        delay(1000)
        val newCompareDeviceData = CompareDeviceData()
        newCompareDeviceData.app_device_id = db.lstUser[0].APP_USER_DEVICEID
        newCompareDeviceData.app_phone_number = db.lstUser[0].APP_USER_PHONE

        val retrofits = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
            .client(OkClient.okHttpClientSecond(db) )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val retrofitsApi = retrofits.create(CompareDeviceApi::class.java)
        retrofitsApi.compareDevice(newCompareDeviceData)
            .enqueue(object : Callback<CompareDeviceResponse> {
                override fun onFailure(call: Call<CompareDeviceResponse>, t: Throwable) {
                    Toast.makeText(this@ActivityHomePage, t.message, Toast.LENGTH_LONG).show()
                }

                override fun onResponse(
                    call: Call<CompareDeviceResponse>,
                    response: Response<CompareDeviceResponse>
                ) {
                    val mResponse = response.body()
                    if (response.isSuccessful) {
                        if (mResponse!!.status == 200.toString()) {

                        } else if (mResponse!!.status == 411.toString()) {
                            Toast.makeText(this@ActivityHomePage, "Logged out", Toast.LENGTH_LONG)
                                .show()
                            val dbb = DB(this@ActivityHomePage)
                            dbb.updateDelete()
                            val ints = Intent(this@ActivityHomePage, MainActivity::class.java)
                            startActivity(ints)
                        }
                    }
                }

            })
    }

    private suspend fun todaySales_accountBalance() {
        delay(1000L)
        getTodaysSales()
        getbalance()
    }

    private suspend fun getTodaysSales() {
        delay(1000L)
        try {
            runOnUiThread {
                binding.todaysSalesProgressbar.visibility = View.VISIBLE
            }
        }catch (e:java.lang.Exception){

        }

        /*  val todaySales = retrofitApi.getTodaySales()
        val resp = todaySales.body()

        try {
            if(todaySales.isSuccessful){
                if (resp!!.status == 200.toString()) {
                    runOnUiThread {
                        todays_sales_progressbar.visibility = View.GONE
                        todays_sales_amt.text = "GH¢: " + resp.data.total_sales
                    }
                }
                if (resp!!.status == 411.toString()) {
                    runOnUiThread {
                        todays_sales_progressbar.visibility = View.GONE
                        todays_sales_amt.text = "GHS 0.00"
                    }
                }
            }else{
                runOnUiThread {
                    todays_sales_progressbar.visibility = View.GONE
                    todays_sales_amt.text = "Loading please....."
                }
            }
        }
        catch (e:Exception){
            runOnUiThread {
                todays_sales_progressbar.visibility = View.GONE
                todays_sales_amt.text = "Loading please....."
            }
        }

       */

        retrofitApi.getTodaySales().enqueue(object : Callback<TodaysSaleResponse> {
            override fun onFailure(call: Call<TodaysSaleResponse>, t: Throwable) {
                binding.todaysSalesProgressbar.visibility = View.GONE
                binding.todaysSalesAmt.text = "Slow Internet / Check your internet"
            }

            override fun onResponse( call: Call<TodaysSaleResponse>, response: Response<TodaysSaleResponse> ) {
                val mResponse = response.body()
                binding.todaysSalesAmt.visibility = View.VISIBLE
                binding.todaysSalesProgressbar.visibility = View.GONE
                if (response.isSuccessful) {
                    if (mResponse!!.status == 200.toString()) {
                        binding.todaysSalesAmt.text = "GH¢: " + mResponse.data.total_sales
                    }
                    if (mResponse!!.status == 411.toString()) {
                        binding.todaysSalesProgressbar.visibility = View.GONE
                        binding.todaysSalesAmt.text = "  GHS 0.00"
                    }
                }
            }

        })
    }

    private fun getbalance() {
        runOnUiThread {
            binding.todaysSalesProgressbar.visibility = View.VISIBLE
        }
        retrofitApii.getBalance().enqueue(object : Callback<BalanceRespons> {
            override fun onFailure(call: Call<BalanceRespons>, t: Throwable) =
                Toast.makeText(this@ActivityHomePage, t.message, Toast.LENGTH_LONG).show()
            override fun onResponse(
                call: Call<BalanceRespons>,
                response: Response<BalanceRespons>
            ) {
                val mResponse = response.body()
                //Toast.makeText(this@HomePageActivity, mResponse.toString(), Toast.LENGTH_LONG).show()
                if (response.isSuccessful) {
                    if (mResponse!!.status == 200.toString()) {
                        runOnUiThread {
                            binding.todaysSalesProgressbar.visibility = View.GONE
                            myBalance = "Current Balance is GH¢: " + mResponse.data.balance
                        }
                    }
                    else if (mResponse!!.status == 411.toString()) {
                        runOnUiThread {
                            binding.todaysSalesProgressbar.visibility = View.GONE
                            myBalance = "Error Occured"
                        }

                    }
                }
            }
        })
    }

    fun unbindMe() {
        val newUnbindData = UnbindData()
        val db = DB(this)
        newUnbindData.merchant_id = db.lstUser[0].APP_USER_MERCHANTID!!.toString()
        newUnbindData.pos_terminal_id = db.lstUser[0].APP_USER_POS_TERMINALID!!.toString()
        newUnbindData.pos_merchant_id = db.lstUser[0].APP_USER_POS_MAERCHANTID!!.toString()
        newUnbindData.app_phone_number = db.lstUser[0].APP_USER_PHONE!!.toString()
        newUnbindData.app_device_id = db.lstUser[0].APP_USER_DEVICEID!!.toString()
        newUnbindData.app_phone_status = 1.toString()
        newUnbindData.app_bind_status = 1.toString()

        retrofitApi_2.unbindDevice(newUnbindData).enqueue(object : Callback<UnbindResponse> {
            override fun onFailure(call: Call<UnbindResponse>, t: Throwable) {
                Toast.makeText(this@ActivityHomePage, t.message, Toast.LENGTH_LONG).show()
            }

            override fun onResponse(
                call: Call<UnbindResponse>,
                response: Response<UnbindResponse>
            ) {
                val mResponse = response.body()
                if (response.isSuccessful) {
                    if (mResponse!!.status == 200.toString()) {
                        Toast.makeText(this@ActivityHomePage, mResponse.message, Toast.LENGTH_LONG)
                            .show()
                        val dbb = DB(this@ActivityHomePage)
                        dbb.updateDelete()
                        val ints = Intent(this@ActivityHomePage, MainActivity::class.java)
                        startActivity(ints)

                    } else if (mResponse!!.status == 411.toString()) {
                        val dbb = DB(this@ActivityHomePage)
                        dbb.updateDelete()
                        /*Toast.makeText(
                            this@HomePageActivity,
                            mResponse.message.toString(),
                            Toast.LENGTH_LONG
                        ).show()*/
                    }
                }

            }

        })
    }

    fun checkAppVersion() {
        //Toast.makeText(this@HomePageActivity, appVersion.toString(), Toast.LENGTH_LONG).show()
        var newAppVersionData = AppVersionData()
        newAppVersionData.app_version = appVersion
        val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
            .client(OkClient.okHttpClientSecond(db) )
            .addConverterFactory(GsonConverterFactory.create()).build()
        val retrofitApi = retrofit.create(AppVersionApi::class.java)
        retrofitApi.getAppVersion(newAppVersionData).enqueue(object : Callback<AppVersionResponse> {
            override fun onFailure(call: Call<AppVersionResponse>, t: Throwable) {
                Toast.makeText(this@ActivityHomePage, t.message, Toast.LENGTH_LONG).show()
            }

            override fun onResponse(
                call: Call<AppVersionResponse>,
                response: Response<AppVersionResponse>
            ) {
                val mResponse = response.body()
                if (response.isSuccessful) {
                    when {
                        mResponse!!.data!!.app_version_code!!.toString() == appVersion -> {
                            //Toast.makeText(this@HomePageActivity, "True", Toast.LENGTH_LONG).show()
                        }
                        else -> {
                            val intenss =
                                Intent(this@ActivityHomePage, ActivityAppVersion::class.java)
                            startActivity(intenss)
                        }
                    }
                }
            }
        })
    }

    fun getNotifcationMessage() {

        return retrofit_3.getMessageMotification().enqueue(object : Callback<GetNotificationMessageResponse> {
                override fun onFailure(call: Call<GetNotificationMessageResponse>, t: Throwable) {
                    Toast.makeText(this@ActivityHomePage, t.message, Toast.LENGTH_LONG).show()
                }

                override fun onResponse(
                    call: Call<GetNotificationMessageResponse>,
                    response: Response<GetNotificationMessageResponse>
                ) {
                    val sResponse = response.body()
                    //Toast.makeText(this@HomePageActivity, sResponse.toString(), Toast.LENGTH_LONG).show()
                   if (response.isSuccessful) {
                        if (response.code() == 200) {

                            if(sResponse!!.data!!.message != null){
                                val alertDialog = AlertDialog.Builder(this@ActivityHomePage)
                                alertDialog.setTitle("Message!!!")
                                alertDialog.setMessage("${sResponse!!.data!!.message}.\n\nThank you.")
                                alertDialog.setPositiveButton("Hide"){_,_ ->

                                }
                                alertDialog.show()
                            }

                        } else if (response.code() == 411) {

                        }
                    }
                }
            })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        supportActionBar!!.title = "Dashboard"
        menuInflater.inflate(R.menu.dashboard_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.notificationBar ->{getNotifcationMessage()}
            R.id.btn_transaction_history -> {
                val history_intent = Intent(this, ActivityHistory::class.java)
                startActivity(history_intent)
            }
        /*    R.id.btn_check_your_settlement_history -> {
                val settle_intent = Intent(this, ActivitySettlement::class.java)
                startActivity(settle_intent)
            }
            R.id.btn_check_balance -> {
                val alertD = AlertDialog.Builder(this)
                alertD.setTitle("Current Balance")
                alertD.setMessage("${myBalance}")
                alertD.setPositiveButton("Hide"){_,_ ->

                }
                alertD.show()
            }*/
           /* R.id.btn_update_pin -> {
                val update_pin_intent = Intent(this, ActivityUpdatePinCode::class.java)
                startActivity(update_pin_intent)
            }*/
         /*   R.id.btn_unbindd_device -> {
                val alert = AlertDialog.Builder(this)
                alert.setTitle("Unbind Device")
                alert.setMessage("Do you want to unbind your account from this device")
                alert.setNegativeButton("Cancel") { _: DialogInterface, _: Int ->

                }
                alert.setPositiveButton("Unbind") { _: DialogInterface, _: Int ->
                    //Toast.makeText(this, "hello", Toast.LENGTH_LONG).show()
                    unbindMe()
                }
                alert.show()
            }*/

           /* R.id.searchTransBar ->{
                val alertDialog = Dialog(this)
                alertDialog.setContentView(R.layout.activity_search_transaction_history)
                val startTime = alertDialog.startDate.text
                val endTime = alertDialog.endDate.text
                alertDialog.show()
                alertDialog.buttonSearchTrans.setOnClickListener {
                    when{
                        startTime.toString() == "" || endTime.toString() == "" -> {Toast.makeText(this, "All fields required", Toast.LENGTH_LONG).show()}
                        else ->{
                            val intent = Intent(this, ActivitySearchtransactionFragment::class.java).apply {
                                this.putExtra("endTime", "${endTime}")
                                this.putExtra("startTime", "${startTime}")
                                alertDialog.hide()
                            }
                            startActivity(intent)
                        }
                    }
                }
            }*/

            R.id.btn_logout ->{
                unbindMe().apply {
                    Toast.makeText(this@ActivityHomePage, "Logged out", Toast.LENGTH_LONG).show()
                    val intent = Intent(Intent.ACTION_MAIN)
                    intent.addCategory(Intent.CATEGORY_HOME)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
            }
        }
        return super.onOptionsItemSelected(item)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        // write no code here if the back button is pressed
    }

    override fun onQueryTextSubmit(query: String?): Boolean {
        TODO("Not yet implemented")
    }

    override fun onQueryTextChange(newText: String?): Boolean {
        TODO("Not yet implemented")
    }
}

