package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityRegistrationFinishedBinding

class ActivityFinishedRegistration  : AppCompatActivity(){

    lateinit var _bind: ActivityRegistrationFinishedBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivityRegistrationFinishedBinding.inflate(layoutInflater)

        bind.apply {
            resgisterBtnClose.setOnClickListener {
                val finshedRgistrtionIntent = Intent(this@ActivityFinishedRegistration, LoginActivity :: class.java)
                startActivity(finshedRgistrtionIntent)
            }
        }
    }
}