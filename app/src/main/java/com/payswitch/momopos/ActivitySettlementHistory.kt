package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.payswitch.momopos.Adapter.SettlementHistoryAdapter
import com.payswitch.momopos.DBHelper.SettlementDBHelper
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityListOfSettlementDaaysBinding


class ActivitySettlementHistory : AppCompatActivity() {

    lateinit var _bind: ActivityListOfSettlementDaaysBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityListOfSettlementDaaysBinding.inflate(layoutInflater)

        setContentView(bind.root)



        bind.apply {

            back.btnBackSettlement.setOnClickListener {
                val intent = Intent(this@ActivitySettlementHistory, ActivityHomePage::class.java)
                startActivity(intent)
            }

            val settlementDBHelper = SettlementDBHelper(this@ActivitySettlementHistory)
            val layoutManager = LinearLayoutManager(this@ActivitySettlementHistory)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            settlementStoredHistoryListView.layoutManager = layoutManager

            val adapter = SettlementHistoryAdapter(this@ActivitySettlementHistory, settlementDBHelper.allSettlement)
            settlementStoredHistoryListView.adapter = adapter

        }
    }

}