package com.payswitch.momopos

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityFullHistoryDetailsBinding

class ActivityFullHistory_Details : AppCompatActivity() {

    lateinit var _bind: ActivityFullHistoryDetailsBinding

    val bind get() = _bind

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivityFullHistoryDetailsBinding.inflate(layoutInflater)

        setContentView(bind.root)

       /* btn_back.setOnClickListener {
            val intent = Intent(this, ActivityHistory::class.java)
            startActivity(intent)
        }*/

        bind.apply {

            //val fnames = intent.getStringExtra("Full_name")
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
            val time = intent.getStringExtra("time")
            val dates = intent.getStringExtra("myDate")

            // fnamee.text = "Full name: " + fnames
            bind.transId.text = "Transaction id:$transaction_id"
            bind.transAmount.text = "Amount:GHS $amount"
            bind.transDescription.text = "Desc: $desc"
            bind.transNumber.text = "Number: $subscriber_number"
            bind.transOperator.text = "Operator: $rSwitch"
            bind.transMerchantId.text = "Merchant id: $merchant_id"
            bind.transStatus.text = "Status: $status"
            bind.transDate.text = "Date: $dates"
            bind.transTime.text = "Time: $time"
            bind.titleStatus.text = "$status"

            if(status == "Approved" || status == "successful" || status == "approved")
            {
                bind.transactionImgSuccess.visibility = View.VISIBLE
                bind.transactionImgFailed.visibility = View.GONE
            }
            else
            {
                bind.transactionImgSuccess.visibility = View.GONE
                bind.transactionImgFailed.visibility = View.VISIBLE
            }
            bind.btnArrowBack.setOnClickListener {
                val intent = Intent(this@ActivityFullHistory_Details, ActivityHistory::class.java)
                startActivity(intent)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        supportActionBar!!.title = "Full Details"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home -> {
               val intent = Intent(this, ActivityHistory::class.java)
                startActivity(intent)
            }
        }
        return super.onOptionsItemSelected(item)
    }



}