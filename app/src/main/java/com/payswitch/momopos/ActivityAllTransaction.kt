package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.payswitch.momopos.Adapter.HistoryAdapter
import com.payswitch.momopos.DBHelper.HistoryDbHelper
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityAccountNotCompletedBinding
import com.payswitch.momopos.databinding.ActivityAllHistoryTransactionBinding


class ActivityAllTransaction : AppCompatActivity() {

    val dbHelper = HistoryDbHelper(this)

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }
    val historyAdapter by lazy{
        HistoryAdapter(this,this)
    }

    lateinit var _bind: ActivityAllHistoryTransactionBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        _bind = ActivityAllHistoryTransactionBinding.inflate(layoutInflater)

        setContentView(bind.root)

        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        bind.recyclerViewAllTransaction.layoutManager  = layoutManager

        viewModelClass.getTransactionsData.observe(this, Observer {
            val adapter = historyAdapter
            adapter.setData(it)
            bind.recyclerViewAllTransaction.adapter = adapter
        })

        val inflater = LayoutInflater.from(this).inflate(R.layout.activity_history_menu, null)
        val bottomSheet = BottomSheetDialog(this)
        bottomSheet.setContentView(inflater)

        inflater.findViewById<TextView>(R.id.btn_all_today_history).setOnClickListener {
            val intent = Intent(this, ActivityAllTransaction::class.java)
            startActivity(intent)
        }

        bind.menuBtn.btnBackk.setOnClickListener {
            val inten = Intent(this, ActivityHistory :: class.java)
            startActivity(inten)
        }

    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        onBackPressed()
    }

    override fun onSupportNavigateUp():Boolean {
        onBackPressed()
        return true
    }
}