package com.payswitch.momopos.Common

import android.content.Context
import android.content.Intent
import android.widget.TextView
import com.payswitch.momopos.InitiateBankTransfer


class Common {
    fun clickable(context: Context, id: TextView, name: String, fullname:String) {
        id.setOnClickListener {
            val intent = Intent(context, InitiateBankTransfer::class.java)
            intent.putExtra("bank_type", name)
            intent.putExtra("fullname", fullname)
            context.startActivity(intent)
        }
    }

}