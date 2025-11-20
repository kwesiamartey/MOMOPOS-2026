package com.payswitch.momopos

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding

class ActivityAppVersion : AppCompatActivity() {

    lateinit var _bind: ActivityIncludeAppVersionLayoutBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActivityIncludeAppVersionLayoutBinding.inflate(layoutInflater)

        setContentView(bind.root)

        bind.apply {
            playstore.setOnClickListener{
                val intent = Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=com.payswitch.momopos"))

                startActivity(intent)
            }
        }
    }
}