package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.os.RemoteException
import android.text.Html
import android.util.Log
import android.view.Window
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.payswitch.momopos.Api.PaymentApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.FinalPaymentData
import com.payswitch.momopos.Responses.FinalPaymentResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.checkStatus.CheckPaymentStatus
import com.payswitch.momopos.databinding.ActivityWithChargesBinding
import com.payswitch.momopos.room.entity.TransactionEntity
import com.payswitch.momopos.singleton.OkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import wangpos.sdk4.base.ICommonCallback
import wangpos.sdk4.libbasebinder.Printer
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class ActivityWithCharges : AppCompatActivity() {
    val db = DB(this)


    val TAG: String = "CommonPrint"
    val mSystem: System? = null
    var mPrinter: Printer? = null
    val tv_info: TextView? = null
    val bloop = false
    var isRunning = false
    var command = 0 // 0 初始化 1 打印 2 获取状态 3 断开
    var print_type = 0


    val retrofit = Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/payment/momo/")
            .client(OkClient.okHttpClientSecond(db)).addConverterFactory(GsonConverterFactory.create()).build()

    val retrofitApi = retrofit.create(PaymentApi::class.java)

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    lateinit var _bind: ActivityWithChargesBinding

    val bind get() = _bind

    var merchant_name: MutableLiveData<String> = MutableLiveData<String>()
    var transaction_id: MutableLiveData<String>  = MutableLiveData<String>()
    var Merchant_id: MutableLiveData<String>  = MutableLiveData<String>()
    var amountss : MutableLiveData<String>  = MutableLiveData<String>()
    var r_switch : MutableLiveData<String?>  = MutableLiveData<String?>()
    var phone_number :MutableLiveData<String?>  = MutableLiveData<String?>()
    var status:MutableLiveData<String?>  = MutableLiveData<String?>()
    var desc:MutableLiveData<String?>  = MutableLiveData<String?>()
    var timed:MutableLiveData<String?>  = MutableLiveData<String?>()
    var statusd:MutableLiveData<String?>  = MutableLiveData<String?>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActivityWithChargesBinding.inflate(layoutInflater)


        setContentView(bind.root)

        print_type = 0
        object : Thread() {
            override fun run() {
                mPrinter = Printer(applicationContext)

                try {
                    mPrinter!!.setPrintType(print_type)
                } catch (e: RemoteException) {
                    e.printStackTrace()
                }
            }

        }.start()




        val rSwitch = intent.getStringExtra("rswitch")
        val message = intent.getStringExtra("message")
        val subscriber_number = intent.getStringExtra("subscriber_number")
        val amount = intent.getStringExtra("amounts")
        val reference = intent.getStringExtra("refrenceNumber")
        val voucher_code = intent.getStringExtra("voucher")
        val trans_id = intent.getStringExtra("transaction_id")

        Log.i("txtxt", trans_id.toString())

        val surgeCharge = intent.getStringExtra("percentage") ?: "0:00"

        bind.apply {

            val sourceString =
                "You are about to receive GHS <b>$amount" + "</b> From <b>$subscriber_number".toString() +"</b>  the customer will be charged GHS <b>$surgeCharge".toString() +"</b>"
            txtChargess.setText(Html.fromHtml(sourceString))

            btnCancelPayment.setOnClickListener {
                val intent = Intent(this@ActivityWithCharges, ActivityHomePage::class.java)
                startActivity(intent)
            }

            btnConfirmMobilePaymentWithCharges.setOnClickListener {
                //progressBar_payment_with_charges_confirmation.visibility = View.VISIBLE
                val dialog = Dialog(this@ActivityWithCharges)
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
                        Toast.makeText(this@ActivityWithCharges, "Error connecting to server, Please check your internet and try again",Toast.LENGTH_LONG).show()
                        val s = SimpleDateFormat("dd/MM/yyyy") //,hh:mm:ss
                        val format: String = s.format(Date())
                        val timeStamp = format

                        val ss = SimpleDateFormat("hh:mm:ss") //,hh:mm:ss
                        val format_time: String = ss.format(Date())
                        val timeSt = format_time

                        if(t.message == "timed out"){

                          //  Toast.makeText(this@ActivityWithCharges, "Timed Out, Retry again", Toast.LENGTH_LONG).show()

                            val transHistoryData = TransactionEntity(
                                fName = db.lstUser[0].APP_USER_FULLNAME,
                                status = "failed",
                                code = "error",
                                reason = "TimeOut",
                                amount = amount.toString(),
                                processing_code = "error",
                                transaction_id = trans_id,
                                desc = "Transaction error: Merchant disapproval or network issue.",
                                subscriber_number = subscriber_number,
                                r_switch = rSwitch,
                                merchant_id = db.lstUser[0].APP_USER_MERCHANTID,
                                date = timeStamp,
                                time = timeSt
                            )

                            GlobalScope.launch(Dispatchers.IO) {
                                viewModelClass.insertIntoRepo(transHistoryData)
                            }

                            val intent = Intent(
                                this@ActivityWithCharges,
                                ActivityFailedPayment::class.java
                            )
                            intent.putExtra("transaction_id",trans_id )
                            intent.putExtra("reason", "TimeOut")
                            intent.putExtra("desc", "Transaction error: Merchant disapproval or network issue.")
                            intent.putExtra("rSwitch", rSwitch)
                            intent.putExtra("merchant_id",db.lstUser[0].APP_USER_MERCHANTID)
                            intent.putExtra("subscriber_number", subscriber_number.toString())
                            intent.putExtra("status", "failed")
                            intent.putExtra("code", "error")
                            intent.putExtra("amount", amount)
                            intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                            intent.putExtra("processing_code","error")
                            intent.putExtra("time", timeSt)
                            startActivity(intent)
                            dialog.hide()

                        }else{
                            Toast.makeText(this@ActivityWithCharges, "Transaction error: Merchant disapproval or network issue.", Toast.LENGTH_LONG).show()
                            val transHistoryData = TransactionEntity(
                                fName = db.lstUser[0].APP_USER_FULLNAME,
                                status = "failed",
                                code = "error",
                                reason = "TimeOut",
                                amount = amount.toString(),
                                processing_code = "error",
                                transaction_id = trans_id,
                                desc = "Transaction error: Merchant disapproval or network issue.",
                                subscriber_number = subscriber_number,
                                r_switch = rSwitch,
                                merchant_id = db.lstUser[0].APP_USER_MERCHANTID,
                                date = timeStamp,
                                time = timeSt
                            )

                            GlobalScope.launch(Dispatchers.IO) {
                                viewModelClass.insertIntoRepo(transHistoryData)
                            }

                            val intent = Intent(
                                this@ActivityWithCharges,
                                ActivityFailedPayment::class.java
                            )
                            intent.putExtra("transaction_id",trans_id )
                            intent.putExtra("reason", "TimeOut")
                            intent.putExtra("desc", "Transaction error: Merchant disapproval or network issue.")
                            intent.putExtra("rSwitch", rSwitch)
                            intent.putExtra("merchant_id",db.lstUser[0].APP_USER_MERCHANTID)
                            intent.putExtra("subscriber_number", subscriber_number.toString())
                            intent.putExtra("status", "failed")
                            intent.putExtra("code", "error")
                            intent.putExtra("amount", amount)
                            intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                            intent.putExtra("processing_code","error")
                            intent.putExtra("time", timeSt)
                            startActivity(intent)
                            dialog.hide()
                        }
                    }

                    override fun onResponse(
                        call: Call<FinalPaymentResponse>,
                        response: Response<FinalPaymentResponse>,
                    ) {
                        val mResponse = response.body()
                        Log.i("mResponsee", "with charges "+mResponse.toString())
                        /*Toast.makeText(
                            this@ActivityWithCharges,
                            response.body().toString(),
                            Toast.LENGTH_LONG
                        ).show()*/
                        if (response.isSuccessful) {
                            if(response.code() == 200){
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
                                        dialog.hide()
                                        val intent = Intent(
                                            this@ActivityWithCharges, ActivitySuccessfulPayment::class.java )

                                        val transHistoryData = TransactionEntity(
                                            fName = db.lstUser[0].APP_USER_FULLNAME,
                                            status =if(mResponse.data.status == null) "Error Occured" else mResponse.data.status ,
                                            code = mResponse.data.code,
                                            reason = mResponse.data.reason,
                                            amount = amount.toString(),
                                            processing_code = mResponse.data.processing_code,
                                            transaction_id = trans_id,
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

                                        intent.putExtra("transaction_id", trans_id)
                                        intent.putExtra("reason", mResponse.data.reason)
                                        intent.putExtra("desc", mResponse.data.desc)
                                        intent.putExtra("rSwitch", mResponse.data.`r-switch`)
                                        intent.putExtra("merchant_id", db.lstUser[0].APP_USER_MERCHANTID)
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

                                        val transHistoryData = TransactionEntity(
                                            fName = db.lstUser[0].APP_USER_FULLNAME,
                                            status = if(mResponse.data.status == null) "Error Occured" else mResponse.data.status,
                                            code = mResponse.data.code,
                                            reason = mResponse.data.reason,
                                            amount = if(mResponse.data.amount == null) amount else amount.toString(),
                                            processing_code = if(mResponse.data.processing_code == null) "TimedOut" else mResponse.data.processing_code,
                                            transaction_id = if(mResponse.data.transaction_id == null) trans_id else mResponse.data!!.transaction_id,
                                            desc = if(mResponse.data.desc == null) "TimedOut" else mResponse.data.desc,
                                            subscriber_number = if(mResponse.data.subscriber_number == null) subscriber_number else mResponse.data.subscriber_number,
                                            r_switch = if(mResponse.data.`r-switch` == null) rSwitch  else mResponse.data.`r-switch`,
                                            merchant_id = if(mResponse.data.merchant_id == null) db.lstUser[0].APP_USER_MERCHANTID else db.lstUser[0].APP_USER_MERCHANTID,
                                            date = timeStamp,
                                            time = timeSt
                                        )

                                        GlobalScope.launch(Dispatchers.IO) {
                                            viewModelClass.insertIntoRepo(transHistoryData)
                                        }

                                        val intent = Intent(this@ActivityWithCharges, ActivityFailedPayment::class.java)
                                        intent.putExtra("transaction_id", trans_id)
                                        intent.putExtra("reason", mResponse.data.reason)
                                        intent.putExtra("desc", if(mResponse.data.desc == null) "TimedOut" else mResponse.data.desc)
                                        intent.putExtra("rSwitch", if(mResponse.data.`r-switch` == null) rSwitch  else mResponse.data.`r-switch`)
                                        intent.putExtra("merchant_id", if(mResponse.data.merchant_id == null) db.lstUser[0].APP_USER_MERCHANTID else db.lstUser[0].APP_USER_MERCHANTID)
                                        intent.putExtra("subscriber_number", if(mResponse.data.subscriber_number == null) subscriber_number else mResponse.data.subscriber_number)
                                        intent.putExtra("status", mResponse.data.status)
                                        intent.putExtra("code", mResponse.data.code)
                                        intent.putExtra("amount", if(mResponse.data.amount == null) amount else amount.toString())
                                        intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                                        intent.putExtra("processing_code", if(mResponse.data.processing_code == null) "TimedOut" else mResponse.data.processing_code)
                                        intent.putExtra("time", timeSt)
                                        intent.putExtra("datte", timeStamp)
                                        startActivity(intent)
                                        dialog.hide()

                                    }
                                    500.toString()-> {
                                        val transHistoryData = TransactionEntity(
                                            fName = db.lstUser[0].APP_USER_FULLNAME,
                                            status = if(mResponse.data.status == null) "Error Occured" else mResponse.data.status,
                                            code = mResponse.data.code,
                                            reason = mResponse.data.reason,
                                            amount = if(mResponse.data.amount == null) amount else amount.toString(),
                                            processing_code = if(mResponse.data.processing_code == null) "TimedOut" else mResponse.data.processing_code,
                                            transaction_id = if(mResponse.data.transaction_id == null) trans_id else mResponse.data!!.transaction_id,
                                            desc = if(mResponse.data.desc == null) "TimedOut" else mResponse.data.desc,
                                            subscriber_number = if(mResponse.data.subscriber_number == null) subscriber_number else mResponse.data.subscriber_number,
                                            r_switch = if(mResponse.data.`r-switch` == null) rSwitch  else mResponse.data.`r-switch`,
                                            merchant_id = if(mResponse.data.merchant_id == null) db.lstUser[0].APP_USER_MERCHANTID else db.lstUser[0].APP_USER_MERCHANTID,
                                            date = timeStamp,
                                            time = timeSt
                                        )

                                        GlobalScope.launch(Dispatchers.IO) { viewModelClass.insertIntoRepo(transHistoryData)
                                        }

                                        val intent = Intent(this@ActivityWithCharges, ActivityFailedPayment::class.java)
                                        intent.putExtra("transaction_id", trans_id)
                                        intent.putExtra("reason", mResponse.data.reason)
                                        intent.putExtra("desc", if(mResponse.data.desc == null) "TimedOut" else mResponse.data.desc)
                                        intent.putExtra("rSwitch", if(mResponse.data.`r-switch` == null) rSwitch  else mResponse.data.`r-switch`)
                                        intent.putExtra("merchant_id", if(mResponse.data.merchant_id == null) db.lstUser[0].APP_USER_MERCHANTID else db.lstUser[0].APP_USER_MERCHANTID)
                                        intent.putExtra("subscriber_number", if(mResponse.data.subscriber_number == null) subscriber_number else mResponse.data.subscriber_number)
                                        intent.putExtra("status", mResponse.data.status)
                                        intent.putExtra("code", mResponse.data.code)
                                        intent.putExtra("amount", if(mResponse.data.amount == null) amount else amount.toString())
                                        intent.putExtra("name", db.lstUser[0].APP_USER_FULLNAME)
                                        intent.putExtra("processing_code", if(mResponse.data.processing_code == null) "TimedOut" else mResponse.data.processing_code)
                                        intent.putExtra("time", timeSt)
                                        intent.putExtra("datte", timeStamp)
                                        startActivity(intent)
                                        dialog.hide()
                                    }
                                    else->{
                                        CheckPaymentStatus(this@ActivityWithCharges, mResponse.data!!.transaction_id!!)
                                    }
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

    /*    fun initFunc(){
        command = 0
        if (isRunning == false) {
            PrintThread().start()
        }
    }*/ //ignore this one

    //This section is intended for the POS device printer. Uncomment it if the app is being installed on POS devices.
    /* fun initFuncPrint(){
        command = 1
        if (isRunning == false) {
            PrintThread().start()
        }
    }

    class ResultInfo() {
        var context: String? = null
        var code: Int = 0
        var type: String? = null
    }

    var mHandler: Handler = object : Handler() {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                1 -> {
                    val msgInfo = msg.obj as ResultInfo
                    val result = """${msgInfo.type} ${msgInfo.context}
                        ${msgInfo.type} return code ${msgInfo.code}"""

                }

                10 -> {}
            }
        }
    }

    private fun initConnection() {
        var result = -1
        try {
            result = mPrinter!!.printInit()
            Log.v(TAG, "init Print result:$result")
            val msgInfo: ResultInfo = ResultInfo()
            msgInfo.code = result
            if (result == 0) {
                msgInfo.context = "Success"
                msgInfo.type = "Connection Print"
            }
            else {
                msgInfo.context = "Failed"
                msgInfo.type = "Connection Print"
            }
            val msg = Message()
            msg.what = 1
            msg.obj = msgInfo
            mHandler.sendMessage(msg)
            mPrinter!!.clearPrintDataCache()
        }
        catch (e: RemoteException) {
            e.printStackTrace()
        }
    }

    private fun CheckBTStatus() {
        try {
            val status = IntArray(1)
            mPrinter!!.getPrinterStatus(status)
            Log.e(TAG, "status is " + status[0])
            val msgInfo: ResultInfo = ResultInfo()
            msgInfo.code = status[0]
            if (status[0] == 0) {
                msgInfo.context = "Success"
                msgInfo.type = "Printer status"
            } else {
                msgInfo.context = "Failed"
                msgInfo.type = "Printer status"
            }
            val msg = Message()
            msg.what = 1
            msg.obj = msgInfo
            mHandler.sendMessage(msg)
        } catch (e: RemoteException) {
            e.printStackTrace()
        }
    }

    private fun blueToothPrint() {
        var result = -1
        try {
            // Print Image (such as logo)
            Log.d(TAG, "blueToothPrint: set density low 3")
            // mPrinter.setGrayLevel(3);
            // testPrintImageBase(result);
            // Print text
            mPrinter!!.setGrayLevel(3)
            testPrintString(-1000)
            // print bar_Code
            // result = mPrinter.printBarCodeBase("1234567890abcdefg", Printer.BarcodeType.CODE_128, Printer.BarcodeWidth.LARGE, 50, 20);
            // print QR_Code
            result = mPrinter!!.printQRCode("Trans_id:${transaction_id.value}\n,Amount:${amountss.value}\n,Date:${timed.value}\n,Status:${status.value}", 200, Printer.Align.CENTER)
            result = mPrinter!!.printString(" ", 12, Printer.Align.CENTER, false, false)
            result = mPrinter!!.printString("---------------------", 12, Printer.Align.CENTER, false, false)
            result = mPrinter!!.printString("Thank you for the purchase", 16, Printer.Align.CENTER, false, false)
            result = mPrinter!!.printString(" ", 15, Printer.Align.CENTER, false, false)
            result = mPrinter!!.printString(" ", 15, Printer.Align.CENTER, false, false)

            //laguage print
            Log.d(TAG, "blueToothPrint: set density high 1$result")
            Log.d(TAG, "blueToothPrint: set density high 1")
            mPrinter!!.setGrayLevel(1)
            //result = testPrintLaguage(-1000)
            //print end reserve height
            Log.d(TAG, "blueToothPrint: hank$result")
            result = mPrinter!!.printPaper(50)
            Log.d(TAG, "printPaper result: $result")

            result = mPrinter!!.printFinish()
            Log.d(TAG, "printFinish result: $result")
            val msgInfo: ResultInfo = ResultInfo()
            msgInfo.code = result
            if (result == 0) {
                msgInfo.context = "Printing..."
                msgInfo.type = "Print content"
            } else {
                msgInfo.context = "Function Call failed"
                msgInfo.type = "Print content"
            }
            val msg = Message()
            msg.what = 1
            msg.obj = msgInfo
            mHandler.sendMessage(msg)
            // disConnectionBT();
        } catch (e: RemoteException) {
            e.printStackTrace()
        }
    }

    private fun disConnectionBT() {
        var result = -1
        try {
            result = mPrinter!!.printFinish()
            Log.v(TAG, "printFinish result:$result")
            val msgInfo: ResultInfo = ResultInfo()
            msgInfo.code = result
            if (result == 0) {
                msgInfo.context = "Success"
                msgInfo.type = "disconnection Print"
            } else {
                msgInfo.context = "Failed"
                msgInfo.type = "disconnection Print"
            }
            val msg = Message()
            msg.what = 1
            msg.obj = msgInfo
            mHandler.sendMessage(msg)
        } catch (e: RemoteException) {
            e.printStackTrace()
        }
    }

    /**
     * PrinterControl(int command,请求状态，必需域	1	HEX1	0x01 开始打印（打开打印机）
     * 0x02 打印中，用于数据传输
     * 0x03 走纸
     * 0x0A 结束打印（关闭打印机）
     * int length,打印数据长度/走纸长度，必需域	N	HEX2	最大1024，高字节在前，开始和结束时如果无数据，传0
     * byte[] data)打印点阵数据（可选域）	N	HEX	开始和结束也可以传输数据
     */

    inner class PrintThread() : Thread() {
        override fun run() {
            isRunning = true
            do {
                when (command) {
                    0 -> initConnection()
                    1 -> blueToothPrint()
                    2 -> CheckBTStatus()
                    3 -> disConnectionBT()
                    else -> {}
                }
            } while (bloop)
            isRunning = false
        }
    }

    private val icallback: ICommonCallback = object : ICommonCallback.Stub() {
        @Throws(RemoteException::class)
        override fun CommonCallback(code: Int): Int {
            Log.e("CommonCallback", "code is$code")
            val msgInfo: ResultInfo = ResultInfo()
            msgInfo.code = code
            msgInfo.context = "" + code
            msgInfo.type = "CallBace Code"
            when (code)
            {
                10 -> {
                    msgInfo.context = "Print end"
                    msgInfo.type = "Print content"
                }
                0 -> {
                    msgInfo.context = "normal"
                    msgInfo.type = "get Printer status"
                }
                2 -> {
                    msgInfo.context = "Out of paper"
                    msgInfo.type = "get Printer status"
                }
            }
            val msg = Message()
            msg.what = 1
            msg.obj = msgInfo
            mHandler.sendMessage(msg)
            return 0
        }
    }

   /* fun getESCData(): ByteArray {
        val data = ArrayList<ByteArray>()
        data.add(BTPrinterCommand.RESET)
        data.add(BTPrinterCommand.LINE_SPACING_DEFAULT)
        data.add(BTPrinterCommand.ALIGN_CENTER)
        data.add(BTPrinterCommand.getdata("微智智能终端 签购单"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("POS SALES SLIP"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("--------------------------------"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("MERCHANT NAME"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata(BTPrinterCommand.printTwoData("商户名称", "CUPTEST")))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("MERCHANT NO"))
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "商户编号",
                    "000000000000001"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("TERMINAL NO"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata(BTPrinterCommand.printTwoData("终端编号", "98765432")))
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "操作员号(OPERATOR)",
                    "01"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "卡号(CARD NUMBER)",
                    "4761 73** **** 0010"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("--------------------------------"))
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "发卡行号(ISS NO)",
                    "14334"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "收单行号(ACQ NO)",
                    "54546"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "交易类别(TXN TYPE)",
                    "GOODS/Purchase"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "有效期(EXP.DATE)",
                    "2020/12"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "批次号(BATCH NO)",
                    "000002"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "凭证号(VOUCHER NO)",
                    "000093"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "授权码(AUTH NO)",
                    "98765432"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(
            BTPrinterCommand.getdata(
                BTPrinterCommand.printTwoData(
                    "日期/时间(DATE/TIME)",
                    "2017/10/25 10:22:08"
                )
            )
        )
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata(BTPrinterCommand.printTwoData("金额(AMOUT)", "RMB 5.00")))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata(BTPrinterCommand.printTwoData("小费(TIPS)", "RMB 0.00")))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata(BTPrinterCommand.printTwoData("总计(TOTAL)", "RMB 5.00")))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("--------------------------------"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.ALIGN_LEFT)
        data.add(BTPrinterCommand.getdata("备注:"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("REFERENCE:"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("ARQC: 882D8427A268E214"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("AID: A0000000031010"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("TVR: 8080000800"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("TSI: 6800"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("ATC: 0001"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("应用标签: VISACREDIT"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("首选名称: VISA DebitCredit"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.ALIGN_CENTER)
        data.add(BTPrinterCommand.getdata("--------------------------------"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("本人确认以上交易，同意将其记入本卡帐户"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("I ACKNOWLEDGE SATISFACTORY"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("I RECEIPT OF RELATIVE GOODS/SERVICES"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("--------------------------------"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.getdata("商户存根  MERCHANT COPY"))
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.printLine)
        data.add(BTPrinterCommand.printLine)
        return BTPrinterCommand.setCommand(data)
    }*/

    /*private fun testPrintLaguage(result: Int): Int {
        var result = result
        try {
            result = mPrinter!!.printString(
                "A number of national languages, for example：",
                22,
                Printer.Align.LEFT,
                true,
                false
            )
            //法语
            result = mPrinter!!.printString(
                "Bonjour Comment ça va Au revoir!",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //德语
            result = mPrinter!!.printString(
                "Guten Tag Wie geht's?Auf Wiedersehen.",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //阿拉伯语
            result = mPrinter!!.printString(
                " في متصفحه. عبارة اصفحة ارئيسية تستخدم أيضاً إشا",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //乌克兰语
            result = mPrinter!!.printString(
                "Доброго дня Як справи? Бувайте!",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //格鲁吉亚语
            result = mPrinter!!.printString(
                "გამარჯობა（gamarǰoba）კარგად（kargad）",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //韩语
            result = mPrinter!!.printString(
                "안녕하세요 잘 지내세요 안녕히 가세요!",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //日语
            result = mPrinter!!.printString(
                "こんにちは お元気ですか またね！",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //印尼语
            result = mPrinter!!.printString(
                "Selamat Pagi/Siang Apa kabar? Sampai nanti!",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //南非荷兰语
            result = mPrinter!!.printString(
                "Goeie dag Hoe gaan dit? Totsiens!",
                25,
                Printer.Align.CENTER,
                true,
                false
            )
            //....
            return result
        }
        catch (e: RemoteException)
        {
            e.printStackTrace()
            return -1001
        }
    }*/

    private fun testPrintString(result: Int) {
        var result = result
        try {
            //default content print
            result = mPrinter!!.printString("www.theteller.net", 25, Printer.Align.CENTER, true, false)
            result = mPrinter!!.printString("https://play.google.com/store/apps/details?id=com.payswitch.momopos", 15,
                Printer.Align.CENTER,
                false,
                false
            )
            result = mPrinter!!.printString("---------------------", 30, Printer.Align.CENTER, false, false)
            result = mPrinter!!.printStringExt("Receipt", 0, 0f, 2.0f, Printer.Font.DEFAULT_BOLD,
                30,
                Printer.Align.LEFT,
                false,
                false,
                false
            )
            result = mPrinter!!.printString("---------------------", 12, Printer.Align.CENTER, false, false)
            result = mPrinter!!.printStringExt("Merchant name: ${merchant_name.value}", 0, 0f, 2.0f, Printer.Font.DEFAULT, 16,
                Printer.Align.LEFT,
                false,
                false,
                false
            )
            result = mPrinter!!.printString("Transaction id: ${transaction_id.value}", 16, Printer.Align.LEFT, false, false)
            result = mPrinter!!.printString("Merchant id: ${Merchant_id.value}", 16, Printer.Align.LEFT, false, false)
            result = mPrinter!!.printString("Amount: ${amountss.value}", 16, Printer.Align.LEFT, false, false)
            result = mPrinter!!.printString("Network: ${r_switch.value}", 16, Printer.Align.LEFT, false, false)
            result = mPrinter!!.printString("Subscriber: ${phone_number.value}", 16, Printer.Align.LEFT, false, false)
            result = mPrinter!!.printString("Status: ${status.value}", 16, Printer.Align.LEFT, false, false)
            //default content is too long to wrap
            result = mPrinter!!.printString("Desc: ${desc.value}", 16, Printer.Align.LEFT, false, false)
            //font style print

            val proportionArray = intArrayOf(3, 1, 1, 1)
            val contentArray = arrayOf("Face mask", "1.5", "3.0", "PST")
//            result = mPrinter.printMultiseriateString(proportionArray,contentArray, 25, Align.LEFT, false, false);
//            proportionArray = new int[]{3,1,1,1};
//            contentArray = new String[] {"84 Disinfectant", "1.5", "3.0", "PST"};
//            result = mPrinter.printMultiseriateString(proportionArray,contentArray, 25, Align.LEFT, false, false);
//            proportionArray = new int[]{4,1,1};
//            contentArray = new String[] {"subtotal", "3.0", "6.0"};
//            result = mPrinter.printMultiseriateString(proportionArray,contentArray, 25, Align.LEFT, false, false);
            Log.d(TAG, "testPrintString: result == $result")
            val status = IntArray(1)
            mPrinter!!.getPrinterStatus(status)
            Log.e(TAG, "status is hank " + status[0])
        } catch (e: RemoteException) {
            e.printStackTrace()
            Log.e(TAG, "testPrintString: 异常 result $result")
        }
    }

    private fun testPrintImage(result: Int) {
        var result = result
        try {
            val inputStream = assets.open("google_icon.jpg")
            val bitmap = BitmapFactory.decodeStream(inputStream)
            result = mPrinter!!.printImage(bitmap, 384, Printer.Align.CENTER)
            bitmap.recycle()
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (ex: RemoteException) {
            ex.printStackTrace()
        }
    }

    private fun testPrintImageBase(result: Int) {
        var result = result
        try {
            val inputStream = assets.open("google_icon.jpg")
            val bitmap = BitmapFactory.decodeStream(inputStream)
            result = mPrinter!!.printImageBase(bitmap, 100, 100, Printer.Align.LEFT, 0)
            bitmap.recycle()
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (ex: RemoteException) {
            ex.printStackTrace()
        }
    } */




    fun formatAmount(amount: String): String {
        return try {
            // Check if it's numeric and at least 12 digits (ISO8583 typical format)
            if (amount.matches(Regex("^\\d{12}$"))) {
                val value = amount.toLong() / 100.0  // divide by 100 to get cedis
                "GHS %.2f".format(value) // format with 2 decimal places
            } else {
                amount // return original if not in that format
            }
        } catch (e: Exception) {
            amount // fallback in case of parsing error
        }
    }

}