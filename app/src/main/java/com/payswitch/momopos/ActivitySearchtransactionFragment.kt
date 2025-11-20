package com.payswitch.momopos


import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.payswitch.momopos.Adapter.PulledAdaper
import com.payswitch.momopos.Adapter.SearchPulledAdaper
import com.payswitch.momopos.Api.PulledTransactions
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.Model.SearhedTransactionPulled
import com.payswitch.momopos.Model.TransactionHistoryPalyload
import com.payswitch.momopos.Responses.TransactionResponses
import com.payswitch.momopos.Responses.myData
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivitySearchTransactionHistoryFragmentBinding
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import com.payswitch.momopos.singleton.OkClient
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ActivitySearchtransactionFragment :AppCompatActivity(){

    var db =  DB(this)

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }


    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/")
            .client(OkClient.okHttpClientSecond(db))
            .addConverterFactory(GsonConverterFactory.create()).build()

    private val retrofitApi = retrofit.create(PulledTransactions::class.java)


    lateinit var _bind: ActivitySearchTransactionHistoryFragmentBinding

    val bind get() = _bind

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind =  ActivitySearchTransactionHistoryFragmentBinding.inflate(layoutInflater)

        setContentView(R.layout.activity_search_transaction_history_fragment)


        viewModelClass.getTransactionsDataPulled.observe(this, Observer {
            val layoutManager = LinearLayoutManager(this)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            bind.recyclerSearcedTransaction.layoutManager  = layoutManager
            val adapter = SearchPulledAdaper(this, it as List<PulledTransactionEntity>)
            bind.recyclerSearcedTransaction.adapter = adapter
        })

        GlobalScope.launch {
            clearDatabase()
            getTransaction()
        }
    }

    suspend fun getTransaction() {

        runOnUiThread {
            bind.searchedProgressBar.visibility = View.VISIBLE
        }
        delay(2000L)
        val transactionHistoryPalyload = TransactionHistoryPalyload(
            pos_merchant_id = db.lstUser[0].APP_USER_POS_MAERCHANTID.toString(),
            pos_terminal_id = db.lstUser[0].APP_USER_POS_TERMINALID.toString(),
            merchant_id = db.lstUser[0].APP_USER_MERCHANTID.toString(),
            app_phone_number = db.lstUser[0].APP_USER_PHONE.toString(),
            app_bind_status = 1,
            app_phone_status = 1,
            app_device_id = db.lstUser[0].APP_USER_DEVICEID.toString(),
            start_date =  intent.getStringExtra("startTime"),
            end_date = intent.getStringExtra("endTime")

        )

        retrofitApi.getTransactionRange(transactionHistoryPalyload)
            .enqueue(object : Callback<TransactionResponses> {
                override fun onResponse(
                    call: Call<TransactionResponses>,
                    response: Response<TransactionResponses>,
                ) {
                    val mResponses = response.body()!!.data
                    if (response.isSuccessful) {
                        if (response.code() == 200) {
                            mResponses?.let {see->
                                Log.i("Tag", mResponses.toString())
                                runOnUiThread {
                                    bind.totalSearchedTransaction.text = "Total number of transaction: "+mResponses.size.toString()
                                    bind.searchedProgressBar.visibility = View.GONE
                                }


                                    val flow = flow{
                                        for(i in see){
                                            emit(i)
                                        }
                                    }
                                GlobalScope.launch {
                                    flow.collect { doing ->
                                        val pulledTransactionEntity = PulledTransactionEntity(
                                            transaction_id = doing.transaction_id,
                                            amount = doing.amount,
                                            subscriber_number = doing.subscriber_number,
                                            subscriber_email = doing.subscriber_email,
                                            r_switch = doing.r_switch,
                                            description = doing.description,
                                            response_transaction_id = doing.response_transaction_id,
                                            response_status = doing.response_status,
                                            response_reason = doing.response_reason,
                                            response_code = doing.response_code,
                                            creation_date = doing.creation_date
                                        )
                                        viewModelClass.insertIntoRepoPulled(
                                            pulledTransactionEntity)
                                    }
                                }
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<TransactionResponses>, t: Throwable) {
                    Toast.makeText(this@ActivitySearchtransactionFragment, t.message, Toast.LENGTH_LONG).show()
                }
            })
    }

    fun clearDatabase() {
        viewModelClass.deleteFromRepoPulled()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        supportActionBar!!.title = "Query Transactions"
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
           android.R.id.home -> {onBackPressed()}
        }
        return super.onOptionsItemSelected(item)
    }
}