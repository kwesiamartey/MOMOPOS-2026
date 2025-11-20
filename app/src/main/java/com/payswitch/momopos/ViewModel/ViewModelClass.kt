package com.payswitch.momopos.ViewModel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.payswitch.momopos.otherData.OtherDataClass
import com.payswitch.momopos.room.repository.Repository
import com.payswitch.momopos.room.database.TransactionDatabase
import com.payswitch.momopos.room.entity.PulledTransactionEntity
import com.payswitch.momopos.room.entity.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ViewModelClass (application: Application) : AndroidViewModel(application){
    private val context = getApplication<Application>().applicationContext
    var pulledId:Int?=null
    var reason:String? = null
    var description:String? = null
    var merchant_id:String? = null
    var netork_operator:String?=null
    val subscriber_number:MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val key:MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    var transaction_id:String?=null
    var amount:String?=null
    var company_name:String?=null
    var amount_for_card:String?=null


    val transaction_ids :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val pos_merchant_id :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val pos_terminal_id :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val merchant_ids :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val app_phone_number :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val app_bind_status :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val app_phone_status :MutableLiveData<String> by lazy{ MutableLiveData<String>() }
    val app_device_id :MutableLiveData<String> by lazy{ MutableLiveData<String>() }



    val repository:Repository
    val getTransactionsData: LiveData<List<TransactionEntity>>
    val getTransactionsDataPulled: LiveData<List<PulledTransactionEntity>>

    init {
        isNetworkAvailable()
        val transactionDao = TransactionDatabase.invoke(application).getDao()
        repository = Repository(transactionDao)
        getTransactionsData = repository.gettransactionDao
        getTransactionsDataPulled = repository.gettransactionDaoPulled
    }

    suspend fun insertIntoRepo(transactionEntity: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertDao(transactionEntity)
        }
    }

    suspend fun insertIntoRepoPulled(pulledTransactionEntity: PulledTransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertDaoPulled(pulledTransactionEntity)
        }
    }

     fun deleteFromRepo() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDao()
        }
    }

    fun deleteFromRepoPulled() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDaoPulled()
        }
    }

    suspend fun updateRepo(transactionEntity: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDao(transactionEntity)
        }
    }

    suspend fun updateRepoPulled(pulledTransactionEntity: PulledTransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDaoPulled(pulledTransactionEntity)
        }
    }

    fun searchDatabase(searchQuery:String) : LiveData<List<PulledTransactionEntity>>{
        return repository.searchDatabase(searchQuery)
    }

    fun updateRecord(pulledTransactionEntity: PulledTransactionEntity){
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDaoPulled(pulledTransactionEntity)
        }
    }

    fun searchDatabaseToday(transactionEntity: String):LiveData<List<TransactionEntity>>{
        return repository.searchDatabaseToday(transactionEntity)
    }

    fun isNetworkAvailable(): Boolean {
        // register activity with the connectivity manager service
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // if the android version is equal to M
        // or greater we need to use the
        // NetworkCapabilities to check what type of
        // network has the internet connection
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            // Returns a Network object corresponding to
            // the currently active default data network.
            val network = connectivityManager.activeNetwork ?: return false

            // Representation of the capabilities of an active network.
            val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false

            return when {
                // Indicates this network uses a Wi-Fi transport,
                // or WiFi has network connectivity
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true

                // Indicates this network uses a Cellular transport. or
                // Cellular has network connectivity
                activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true

                // else return false
                else -> false
            }
        } else {
            // if the android version is below M
            @Suppress("DEPRECATION") val networkInfo =
                connectivityManager.activeNetworkInfo ?: return false
            @Suppress("DEPRECATION")
            return networkInfo.isConnected
        }
    }
}