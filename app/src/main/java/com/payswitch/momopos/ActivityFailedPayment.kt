package com.payswitch.momopos

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import com.payswitch.momopos.Api.PaymentApi
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.Model.CheckTransactionStatus
import com.payswitch.momopos.Model.TransHistoryData
import com.payswitch.momopos.PrinterClass.MainAct
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityFailedPaymentBinding
import com.payswitch.momopos.singleton.OkClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.Date


class ActivityFailedPayment : AppCompatActivity() {

    val dbHelper = HistoryDbHelper(this)
    val db = DB(this)

    lateinit var _bind: ActivityFailedPaymentBinding
    var com_name:String?=null
    val bind get() = _bind


    lateinit var viewModel: ViewModelClass

    @SuppressLint("SimpleDateFormat")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActivityFailedPaymentBinding.inflate(layoutInflater)
        setContentView(bind.root)

        viewModel = ViewModelProvider(this).get(ViewModelClass::class.java)

        val s = SimpleDateFormat("MM/yyyy") //,hh:mm:ss
        val format: String = s.format(Date())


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
        val company_name = intent.getStringExtra("name")


        viewModel.pos_merchant_id.value = db.lstUser[0].APP_USER_MERCHANTID
        viewModel.pos_terminal_id.value = db.lstUser[0].APP_USER_POS_TERMINALID
        viewModel.merchant_ids.value = db.lstUser[0].APP_USER_MERCHANTID
        viewModel.app_phone_number.value = db.lstUser[0].APP_USER_PHONE
        viewModel.app_bind_status.value = 1.toString()
        viewModel.app_phone_status.value = 1.toString()
        viewModel.app_device_id.value = db.lstUser[0].APP_USER_DEVICEID


        bind.apply {

            bind.txtSuccessfullPaymentApproved.text = reason
            bind.txtSuccessfullPaymentDesc.text = "$desc"
            bind.txtSuccessfullPaymentMerchantId.text = "$merchant_id"
            bind.txtSuccessfullPaymentOperator.text = "$rSwitch"
            bind.txtSuccessfullPaymentSubscriberNumber.text = "$subscriber_number"
            bind.txtSuccessfullPaymentTransactionId.text = "$transaction_id"
            bind.txtSuccessfullPaymentAmount.text = "$amount"
            bind.txtCompnayName.text = db.lstUser[0].APP_USER_FULLNAME

            bind.btnClose.setOnClickListener {
                val intent = Intent(this@ActivityFailedPayment, ActivityHomePage::class.java)
                startActivity(intent)
            }

            bind.checkStatus.setOnClickListener {
                checkingTransactionStatus(transaction_id.toString())
                //Toast.makeText(this,"$reason + $desc + $merchant_id + $rSwitch + $subscriber_number + $transaction_id + $amount", Toast.LENGTH_SHORT ).show();
            }
        }
    }


    fun checkingTransactionStatus(transaction_id : String){
        when(transaction_id){
            "000000000" -> {
                Toast.makeText(this,"This transaction ID is invalid, and the payment did not go through. Please try again.", Toast.LENGTH_SHORT ).show();
            }
            null -> {
                Toast.makeText(this,"This transaction ID is invalid, and the payment did not go through. Please try again.", Toast.LENGTH_SHORT ).show();
            }
            else ->{

                val intent = Intent(this@ActivityFailedPayment, ActivityChectkHistoryStatus::class.java)
                intent.putExtra("transaction_id",transaction_id )
                startActivity(intent)
            }
        }
    }


    fun printMyReceipt(
        reason:String,
        desc:String,
        merchant_id:String,
        rSwitch:String,
        subscriber_number:String,
        transaction_id:String,
        amount:String,
        c_name:String,
        format:String,
    ){
        val mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        if (mBluetoothAdapter == null)
        {
            val alertDialog = AlertDialog.Builder(this@ActivityFailedPayment)
            alertDialog.setTitle("Bluetooth device not found")
            alertDialog.setMessage("Make sure the bluetooth device is turned on")
            alertDialog.setNegativeButton("close"){_,_ ->

            }
            alertDialog.show()
        }
        else if (!mBluetoothAdapter.isEnabled)
        {
            val alertDialog = AlertDialog.Builder(this@ActivityFailedPayment)
            alertDialog.setTitle("Bluetooth device not found")
            alertDialog.setMessage("Make sure the bluetooth device is turned on")
            alertDialog.setNegativeButton("close"){_,_ ->

            }
            alertDialog.show()
        }
        else {
            // Bluetooth is enabled
            val intent = Intent(this@ActivityFailedPayment, MainAct::class.java)
            intent.putExtra("reason", "$reason")
            intent.putExtra("description", "$desc")
            intent.putExtra("merchant_id", "$merchant_id")
            intent.putExtra("netork_operator", "$rSwitch")
            intent.putExtra("subscriber_number", "$subscriber_number")
            intent.putExtra("transaction_id", transaction_id)
            intent.putExtra("amount", "$amount")
            intent.putExtra("name", "$c_name")
            intent.putExtra("time", "$format")
            startActivity(intent)
        }
    }
}


