package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityAccountNotCompletedBinding
import com.payswitch.momopos.databinding.ActiviyExistingAccountButNotOnMposBinding

class AccountNotCompleted : AppCompatActivity() {

    lateinit var _bind: ActivityAccountNotCompletedBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityAccountNotCompletedBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.apply {
            eBtn.setOnClickListener {
                val inten_n = Intent(this@AccountNotCompleted, MainActivity :: class.java)
                startActivity(inten_n)
            }
        }
    }
}