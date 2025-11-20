package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActiviyExistingAccountButNotOnMposBinding

class ExistingAccountButNotOnMpos : AppCompatActivity() {

    lateinit var _bind: ActiviyExistingAccountButNotOnMposBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActiviyExistingAccountButNotOnMposBinding.inflate(layoutInflater)

        setContentView(R.layout.activiy_existing_account_but_not_on_mpos)

        bind.apply {
            eBtn.setOnClickListener {
                val inten_e = Intent(this@ExistingAccountButNotOnMpos, LoginActivity :: class.java)
                startActivity(inten_e)
            }
        }

    }
}