package com.payswitch.momopos

import android.app.Dialog
import android.content.Intent
import android.opengl.Visibility
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.*
import androidx.recyclerview.widget.LinearLayoutManager
import com.payswitch.momopos.Adapter.HistoryAdapter
import com.payswitch.momopos.Adapter.PulledAdaper
import com.payswitch.momopos.Api.PulledTransactions
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.TransactionHistoryPalyload
import com.payswitch.momopos.Responses.TransactionResponses
import com.payswitch.momopos.Responses.myData
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityLastMonthHistoryBinding
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import com.payswitch.momopos.room.entity.TransactionEntity
import com.payswitch.momopos.singleton.OkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ActivityLastWeek : AppCompatActivity(), SearchView.OnQueryTextListener {
    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }

    val db = DB(this)

    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
            .client(OkClient.okHttpClientSecond(db))
            .addConverterFactory(GsonConverterFactory.create()).build()

    private val retrofitApi = retrofit.create(PulledTransactions::class.java)

    val pulledAdaper by lazy {
        PulledAdaper(this,this)
    }

    lateinit var _bind: ActivityLastMonthHistoryBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind = ActivityLastMonthHistoryBinding.inflate(layoutInflater)

        setContentView(bind.root)

        GlobalScope.launch(Dispatchers.IO) {

            clearDatabase()
        }

        /*val inflater = LayoutInflater.from(this).inflate(R.layout.activity_history_menu, null)
        val bottomSheet = BottomSheetDialog(this)
        bottomSheet.setContentView(inflater)

        btn_backk.setOnClickListener {
            val inten = Intent(this, ActivityHistory :: class.java)
            startActivity(inten)
        }

        inflater.btn_all_today_history.setOnClickListener {
            val intent = Intent(this, ActivityAllTransaction::class.java)
            startActivity(intent)
        }
*/


        bind.apply {

            btnArrowBack.setOnClickListener {
                val intent = Intent(this@ActivityLastWeek, ActivityHomePage::class.java)
                startActivity(intent)
            }

            wrapper.today.setOnClickListener {
                val intent = Intent(this@ActivityLastWeek, ActivityHistory::class.java)
                startActivity(intent)
            }
            wrapper.yesterday.setOnClickListener {
                val intent = Intent(this@ActivityLastWeek, ActivityYesterdayHistory::class.java)
                startActivity(intent)
            }
            wrapper.thisweek.setOnClickListener {
                val intent = Intent(this@ActivityLastWeek, ActivitythisweekHistory::class.java)
                startActivity(intent)
            }
            wrapper.lastweek.setOnClickListener {
                val intent = Intent(this@ActivityLastWeek, ActivityLastWeek::class.java)
                startActivity(intent)
            }
            wrapper.thismonth.setOnClickListener {
                val intent = Intent(this@ActivityLastWeek, ActivityThisMonth::class.java)
                startActivity(intent)
            }

        }


        getTransaction()
        showTransaction()
    }

    fun showTransaction(){
        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        bind.recyclerViewlastweekTransaction.layoutManager = layoutManager
        viewModelClass.getTransactionsDataPulled.observe(this, Observer {
            val adapter = pulledAdaper
            adapter.setData(it)
            bind.recyclerViewlastweekTransaction.adapter = adapter
        })
    }

    fun clearDatabase() {
        viewModelClass.deleteFromRepoPulled()
    }

    fun getTransaction() {
        bind.lastweekProgressBar.visibility = View.VISIBLE
        val transactionHistoryPalyload = TransactionHistoryPalyload(
            pos_merchant_id = db.lstUser[0].APP_USER_POS_MAERCHANTID.toString(),
            pos_terminal_id = db.lstUser[0].APP_USER_POS_TERMINALID.toString(),
            merchant_id = db.lstUser[0].APP_USER_MERCHANTID.toString(),
            app_phone_number = db.lstUser[0].APP_USER_PHONE.toString(),
            app_bind_status = 1,
            app_phone_status = 1,
            app_device_id = db.lstUser[0].APP_USER_DEVICEID.toString()
        )
        retrofitApi.getLastWeekTransaction(transactionHistoryPalyload)
            .enqueue(object : Callback<TransactionResponses> {
                override fun onResponse(
                    call: Call<TransactionResponses>,
                    response: Response<TransactionResponses>,
                ) {
                    val mResponses = response.body()!!.data
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            if (mResponses.size == 0) {
                                bind.txtNoLastWeekTrans.visibility = View.VISIBLE
                                bind.txtNoLastWeekTrans.text =
                                    "Total Number of Transactions: ${mResponses.size.toString()}"
                                bind.lastweekProgressBar.visibility = View.GONE
                            } else {
                                mResponses?.let { me ->
                                    val flow = flow<myData> {
                                        for (i in me) {
                                            emit(i)
                                        }
                                    }
                                    GlobalScope.launch {
                                        flow.collect {
                                            bind.totalTransactions.text =
                                                "Total Number of Transactions: ${mResponses.size.toString()}"

                                            val pulledTransactionEntity = PulledTransactionEntity(
                                                transaction_id = it.transaction_id,
                                                amount = it.amount,
                                                subscriber_number = it.subscriber_number,
                                                subscriber_email = it.subscriber_email,
                                                r_switch = it.r_switch,
                                                description = it.description,
                                                response_transaction_id = it.response_transaction_id,
                                                response_status = it.response_status,
                                                response_reason = it.response_reason,
                                                response_code = it.response_code,
                                                creation_date = it.creation_date
                                            )

                                            GlobalScope.launch(Dispatchers.IO) {
                                                //clearDatabase()
                                                delay(3000L)
                                                runOnUiThread {
                                                    bind.lastweekProgressBar.visibility = View.GONE
                                                }
                                                viewModelClass.insertIntoRepoPulled(
                                                    pulledTransactionEntity)
                                            }

                                        }
                                    }
                                }

                            }
                        }
                    }
                }

                override fun onFailure(call: Call<TransactionResponses>, t: Throwable) {
                    Toast.makeText(this@ActivityLastWeek, t.message, Toast.LENGTH_LONG)
                        .show()
                }
            })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        menuInflater.inflate(R.menu.main_menu, menu)
        supportActionBar!!.title = "Last week History"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        val search = menu!!.findItem(R.id.searchTransBar)
        val searchQueryed = search.actionView as SearchView
        searchQueryed.isSubmitButtonEnabled = true
        searchQueryed.setOnQueryTextListener(this)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                val intent = Intent(this, ActivityHistory::class.java)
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
            searchQuerySubmit(query)
        }
        return true
    }

    override fun onQueryTextChange(query: String?): Boolean {
        if(query != null){
            searchQuerySubmit(query)
        }
        return true
    }

    private fun searchQuerySubmit(query: Any) {
        val search = "%$query%"
        val layoutManager = LinearLayoutManager(this)
        layoutManager.orientation = LinearLayoutManager.VERTICAL
        bind.recyclerViewlastweekTransaction.layoutManager = layoutManager
        viewModelClass.searchDatabase(search).observe(this, Observer {
            val adapter = pulledAdaper
            adapter.setData(it)
            bind.recyclerViewlastweekTransaction.adapter = adapter
        })
    }
}