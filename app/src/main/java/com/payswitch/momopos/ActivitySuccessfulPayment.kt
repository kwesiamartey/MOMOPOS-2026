package com.payswitch.momopos


import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.os.RemoteException
import android.util.Log
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.Model.TransHistoryData
import com.payswitch.momopos.PrinterClass.*
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivitySuccessfulPaymentBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import wangpos.sdk4.base.ICommonCallback
import wangpos.sdk4.libbasebinder.Printer
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*


class ActivitySuccessfulPayment : AppCompatActivity() {

    val dbHelper = HistoryDbHelper(this)
    val db = DB(this)
    lateinit var viewModel: ViewModelClass
    lateinit var _bind: ActivitySuccessfulPaymentBinding
    var com_name:String?=null

    val bind get() = _bind


    @RequiresApi(Build.VERSION_CODES.M)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivitySuccessfulPaymentBinding.inflate(layoutInflater)

        setContentView(bind.root)

        viewModel = ViewModelProvider(this).get(ViewModelClass::class.java)


        GlobalScope.launch(Dispatchers.IO) {
            db.lstUser.forEach {
                bind.txtCompnayName.text = it.APP_USER_FULLNAME
            }
        }

        val s = SimpleDateFormat("MM/yyyy") //,hh:mm:ss
        val format: String = s.format(Date())
        val timeStamp = format

        val transHistoryData = TransHistoryData()
        val transaction_id = intent.getStringExtra("transaction_id")
        val reason = intent.getStringExtra("reason")
        val desc = intent.getStringExtra("desc")
        val rSwitch = intent.getStringExtra("rSwitch")
        val merchant_id = intent.getStringExtra("merchant_id")
        val subscriber_number = intent.getStringExtra("subscriber_number")
        val status = intent.getStringExtra("status")
        val code = intent.getStringExtra("code")
        val amount = intent.getStringExtra("amount")
        val processing_code = intent.getStringExtra("processing_code")
        val name = db.lstUser[0].APP_USER_FULLNAME


        bind.txtSuccessfullPaymentApproved.text = reason
        bind.txtSuccessfullPaymentDesc.text = "$desc"
        bind.txtSuccessfullPaymentMerchantId.text = "$merchant_id"
        bind.txtSuccessfullPaymentOperator.text = "$rSwitch"
        bind.txtSuccessfullPaymentSubscriberNumber.text = "$subscriber_number"
        bind.txtSuccessfullPaymentTransactionId.text = "$transaction_id"
        bind.txtSuccessfullPaymentAmount.text = "$amount"
        bind.txtCompnayName.text = db.lstUser[0].APP_USER_FULLNAME

        viewModel.reason = reason
        viewModel.description = desc
        viewModel.merchant_id = merchant_id
        viewModel.netork_operator = rSwitch
        viewModel.subscriber_number!!.value = subscriber_number
        viewModel.transaction_id =  transaction_id
        viewModel.amount = amount
        viewModel.company_name = "$name"


        bind.btnSuccessPayment.setOnClickListener {
            val intent = Intent(this, ActivityHomePage::class.java)
            startActivity(intent)
        }

        bind.printTextee.setOnClickListener {
            //Toast.makeText(this,"$reason + $desc + $merchant_id + $rSwitch + $subscriber_number + $transaction_id + $amount", Toast.LENGTH_SHORT ).show();

            val mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (mBluetoothAdapter == null) {
                val alertDialog = AlertDialog.Builder(this@ActivitySuccessfulPayment)
                alertDialog.setTitle("Bluetooth device not found")
                alertDialog.setMessage("Make sure the bluetooth device is turned on")
                alertDialog.setNegativeButton("close"){_,_ ->

                }
                alertDialog.show()
            } else if (!mBluetoothAdapter.isEnabled) {
                val alertDialog = AlertDialog.Builder(this@ActivitySuccessfulPayment)
                alertDialog.setTitle("Bluetooth device not found")
                alertDialog.setMessage("Make sure the bluetooth device is turned on")
                alertDialog.setNegativeButton("close"){_,_ ->

                }
                alertDialog.show()
            } else {
                // Bluetooth is enabled
                val intent = Intent(this@ActivitySuccessfulPayment, MainAct::class.java)
                intent.putExtra("reason", "$reason")
                intent.putExtra("description", "$desc")
                intent.putExtra("merchant_id", "$merchant_id")
                intent.putExtra("netork_operator", "$rSwitch")
                intent.putExtra("subscriber_number", "$subscriber_number")
                intent.putExtra("transaction_id", transaction_id)
                intent.putExtra("amount", "$amount")
                intent.putExtra("name", "$com_name")
                intent.putExtra("time", "$format")
                startActivity(intent)
            }
        }
    }
}