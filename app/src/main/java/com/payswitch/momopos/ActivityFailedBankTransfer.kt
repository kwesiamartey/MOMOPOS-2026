package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityFailedBankTransferBinding

class ActivityFailedBankTransfer : AppCompatActivity() {

    lateinit var _bind: ActivityFailedBankTransferBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivityFailedBankTransferBinding.inflate(layoutInflater)

        setContentView(bind.root)

        var status = intent.getStringExtra("status")
        var code = intent.getStringExtra("code")
        var description = intent.getStringExtra("description")
        var account_number = intent.getStringExtra("account_number")
        var account_bank=  intent.getStringExtra("account_bank")
        var transaction_id =intent.getStringExtra("transaction_id")
        var amount = intent.getStringExtra("amount")
        var r_switch = intent.getStringExtra("r-switch")
        var desc = intent.getStringExtra("desc")
        var merchant_id = intent.getStringExtra("merchant_id")


        bind.apply {

            txtTransactionId.text ="Transaction Id: "+ transaction_id
            txtMerchantId.text = "Merchant Id: " + merchant_id
            txtOperator.text = "Operator: " + r_switch
            txtUbscriberNumber.text = "Account Number: " + account_number
            txtApproved.text = "Description: " + description
            txtDesc.text = "Other Info: " + desc



            bind.btnFailedTransfer.setOnClickListener {
                val intent = Intent(this@ActivityFailedBankTransfer, ActivityHomePage::class.java)
                startActivity(intent)
            }

        }



    }
}