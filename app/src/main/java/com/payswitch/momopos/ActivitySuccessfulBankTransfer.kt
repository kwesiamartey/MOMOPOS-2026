package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivitySuccessBankTransferBinding

class ActivitySuccessfulBankTransfer :AppCompatActivity() {

    lateinit var _bind: ActivitySuccessBankTransferBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivitySuccessBankTransferBinding.inflate(layoutInflater)

        setContentView(bind.root)


        val message = intent.getStringExtra("message")
        val name = intent.getStringExtra("name")

        bind.txtMessage.text = "Funds Transfered successfully /n Thank you for doing business with us"

        bind.btnBankTransfer.setOnClickListener {
            val intent = Intent(this, ActivityHomePage::class.java)
            startActivity(intent)
        }
    }
}