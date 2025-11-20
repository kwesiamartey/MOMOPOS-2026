package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActiviyExistingAccountButNotOnMposBinding

class AccountBlocked : AppCompatActivity() {

    lateinit var _bind: ActiviyExistingAccountButNotOnMposBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActiviyExistingAccountButNotOnMposBinding.inflate(layoutInflater)

        setContentView(bind.root)

        bind.apply {
            eBtn.setOnClickListener {
                val inten_b = Intent(this@AccountBlocked, LoginActivity :: class.java)
                startActivity(inten_b)
            }
        }
    }
}