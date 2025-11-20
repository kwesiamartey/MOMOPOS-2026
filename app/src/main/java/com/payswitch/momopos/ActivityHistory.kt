package com.payswitch.momopos

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.payswitch.momopos.Adapter.HistoryAdapter
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityHistoryBinding
import com.payswitch.momopos.databinding.ActivityRegistrationFinishedBinding
import com.payswitch.momopos.room.entity.TransactionEntity
import java.text.SimpleDateFormat
import java.util.*


class ActivityHistory : AppCompatActivity(), SearchView.OnQueryTextListener {

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    val historyAdapter by lazy {
        HistoryAdapter(this, this)
    }

    lateinit var _bind: ActivityHistoryBinding

    val bind get() = _bind


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        _bind= ActivityHistoryBinding.inflate(layoutInflater)

        setContentView(bind.root)


        val s = SimpleDateFormat("MM/yyyy") //,hh:mm:ss
        val format: String = s.format(Date())
        val timeStamp = format

        bind.apply {

            val layoutManager = LinearLayoutManager(this@ActivityHistory)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            recyclerViewHistorySaved.layoutManager = layoutManager

            viewModelClass.getTransactionsData.observe(this@ActivityHistory, Observer {

                it.forEach { me ->
                    if (me.date!!.substring(3) == timeStamp) {
                        //Toast.makeText(this, timeStamp, Toast.LENGTH_LONG).show()
                        val adapter = historyAdapter
                        adapter.setData(it)
                        recyclerViewHistorySaved.adapter = adapter
                    } else if (it == null) {
                        txtNoTodaysTrans.visibility = View.VISIBLE
                    } else if (me.date!!.substring(3) < timeStamp.substring(3)) {
                        //Toast.makeText(this, "this section "+timeStamp, Toast.LENGTH_LONG).show()
                        txtNoTodaysTrans.visibility = View.VISIBLE
                        val transHistoryData = TransactionEntity(
                            fName = me.fName,
                            status = me.status,
                            code = me.code,
                            reason = me.reason,
                            amount = me.amount,
                            processing_code = me.processing_code,
                            transaction_id = me.transaction_id,
                            desc = me.desc,
                            subscriber_number = me.subscriber_number,
                            r_switch = me.r_switch,
                            merchant_id = me.merchant_id,
                            date = me.date,
                            time = me.time
                        )
                        viewModelClass.deleteFromRepo()
                    }
                }
            })


            btnArrowBack.setOnClickListener {
                val intent = Intent(this@ActivityHistory, ActivityHomePage::class.java)
                startActivity(intent)
            }

            wrapper.today.setOnClickListener {
                val intent = Intent(this@ActivityHistory, ActivityHistory::class.java)
                startActivity(intent)
            }
            wrapper.yesterday.setOnClickListener {
                val intent = Intent(this@ActivityHistory, ActivityYesterdayHistory::class.java)
                startActivity(intent)
            }
            wrapper.thisweek.setOnClickListener {
                val intent = Intent(this@ActivityHistory, ActivitythisweekHistory::class.java)
                startActivity(intent)
            }
            wrapper.lastweek.setOnClickListener {
                val intent = Intent(this@ActivityHistory, ActivityLastWeek::class.java)
                startActivity(intent)
            }
            wrapper.thismonth.setOnClickListener {
                val intent = Intent(this@ActivityHistory, ActivityThisMonth::class.java)
                startActivity(intent)
            }


        }
    }



    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        menuInflater.inflate(R.menu.main_menu, menu)
        supportActionBar!!.title = "Transaction History"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)

        val search = menu!!.findItem(R.id.searchTransBar)
        val searchQuery = search.getActionView() as SearchView?
        searchQuery!!.isSubmitButtonEnabled = true
        searchQuery!!.setOnQueryTextListener(this)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            android.R.id.home -> {
                val intent = Intent(this, ActivityHomePage::class.java)
                startActivity(intent)
            }
            R.id.yesterday_m -> {
                val intent = Intent(this, ActivityYesterdayHistory::class.java)
                startActivity(intent)
            }
            R.id.thisweek_m -> {
                val intent = Intent(this, ActivitythisweekHistory::class.java)
                startActivity(intent)
            }
            R.id.lastweek_m -> {
                val intent = Intent(this, ActivityLastWeek::class.java)
                startActivity(intent)
            }

            R.id.thimonth_m -> {
                val intent = Intent(this, ActivityThisMonth::class.java)
                startActivity(intent)
            }

            /*R.id.transSearch ->{
                 val alertDialog = Dialog(this)
                 alertDialog.setContentView(R.layout.activity_search_transaction_history)
                 val startTime = alertDialog.startDate.text
                 val endTime = alertDialog.endDate.text
                 alertDialog.show()
                 alertDialog.buttonSearchTrans.setOnClickListener {
                     when{
                        startTime.toString() == "" || endTime.toString() == "" -> {Toast.makeText(this, "All fields required", Toast.LENGTH_LONG).show()}
                         else ->{
                             val intent = Intent(this, ActivitySearchtransactionFragment::class.java).apply {
                                 this.putExtra("endTime", "${endTime}")
                                 this.putExtra("startTime", "${startTime}")
                                 alertDialog.hide()
                             }
                             startActivity(intent)
                         }
                     }
                 }

            }*/
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onQueryTextSubmit(query: String?): Boolean {
        if(query != null){
           searchQueryDatabase(query)
        }
        return true
    }

    override fun onQueryTextChange(query: String?): Boolean {
        if(query != null){
            searchQueryDatabase(query)
        }
        return true
    }

    private fun searchQueryDatabase(query: String) {
        val searchQuery = "%$query%"
        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        bind.recyclerViewHistorySaved.layoutManager = layoutManager
        viewModelClass.searchDatabaseToday(searchQuery).observe(this, Observer {
            val adapter = historyAdapter
            adapter.setData(it)
            bind.recyclerViewHistorySaved.adapter = adapter
        })
    }
}