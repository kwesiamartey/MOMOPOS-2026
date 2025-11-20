package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.PrinterClass.MainAct
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivitySuccessfullCardProcessBinding


class SuccessfullyCardTransaction : AppCompatActivity() {

    lateinit var _bind: ActivitySuccessfullCardProcessBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivitySuccessfullCardProcessBinding.inflate(layoutInflater)

        setContentView(bind.root)
        supportActionBar!!.hide()

        start()


    }


    fun start(){

        //Toast.makeText(this, intent.getStringExtra("Amount").toString(), Toast.LENGTH_LONG).show()
        /*txt_compnay_name.text = "Basalisa"
        txt_successfull_payment_transaction_id.text = "254896532"
        txt_successfull_payment_merchant_id.text = "1234566789"
        txt_successfull_payment_amount.text = "200"
        txt_successfull_payment_operator.text = "Card"
        txt_successfull_payment_approved.text = "Card Payment"*/


        bind.btnSuccessCardPayment.setOnClickListener {
            val intens = Intent(this, ActivityHomePage::class.java)
            startActivity(intens)
        }

        bind.printTexteeCard.setOnClickListener {
            //Toast.makeText(this,"$reason + $desc + $merchant_id + $rSwitch + $subscriber_number + $transaction_id + $amount", Toast.LENGTH_SHORT ).show();
            val intent = Intent(this, MainAct::class.java)
            intent.putExtra("reason", "Card Payment")
            intent.putExtra("description", "Card Payment")
            intent.putExtra("merchant_id", "1234566789")
            intent.putExtra("subscriber_number", "0249360334r")
            intent.putExtra("transaction_id", "254896532")
            intent.putExtra("amount", "100")
            intent.putExtra("name", "Basalisa")
            startActivity(intent)
        }
    }


    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {

    }


}