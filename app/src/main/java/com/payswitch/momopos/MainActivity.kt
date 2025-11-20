package com.payswitch.momopos

import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import com.payswitch.momopos.DBHelper.DB


class MainActivity : AppCompatActivity() {
    //private var appUpdate: AppUpdateManager? =null
    //private val REQUEST_CODE = 100
    lateinit var db: DB

    /*val viewModelClass:ViewModelClass by lazy {
        ViewModelProvider(this)[ViewModelClass::class.java]
    }
*/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        //appUpdate = AppUpdateManagerFactory.create(this)
        db = DB(this)
        //checkUpdate()


        if(db.lstUser.size != 0)
        {

            Handler().postDelayed({
                    intent = Intent(this, ActivityHomePage :: class.java)
                    startActivity(intent)
                }, 9000L)


            //supportFragmentManager.beginTransaction().replace(R.layout.activity_main, ActivityHomePage()).commit()
        }
        else
        {
            /*intent = Intent(this, LoginActivity :: class.java).apply {
                Handler().postDelayed({
                    startActivity(intent)
                }, 4000L)
            }*/

            Handler().postDelayed({
                supportFragmentManager.beginTransaction().replace(android.R.id.content, LoginActivity()).commit()

            }, 9000L)

        }

        /*when(viewModelClass.isNetworkAvailable()){
            true -> {
                Log.i("internet","connected splash ${viewModelClass.isNetworkAvailable()}")
                GlobalScope.launch(Dispatchers.Default)
                {
                    delay(2000L)
                }
                if(db.lstUser.size != 0)
                {
                    intent = Intent(this, ActivityHomePage :: class.java).apply {
                        Handler().postDelayed({
                            startActivity(intent)
                        }, 4000L)
                    }

                    //supportFragmentManager.beginTransaction().replace(R.layout.activity_main, ActivityHomePage()).commit()

                }
                else
                {
                    *//*intent = Intent(this, LoginActivity :: class.java).apply {
                        Handler().postDelayed({
                            startActivity(intent)
                        }, 4000L)
                    }*//*
                    supportFragmentManager.beginTransaction().replace(android.R.id.content, LoginActivity()).commit()
                }
            }
            else ->{
                Log.i("internet","not connec splasht${viewModelClass.isNetworkAvailable()}")
                try {
                    this.supportFragmentManager.beginTransaction().replace(android.R.id.content, NoSignalWifiFragment()).commit()
                }catch (e:Exception){}
            }
        }*/
    }

    /*  override fun onResumeFragments() {
        super.onResumeFragments()
        Handler(Looper.myLooper()!!).postDelayed({
            try {
                if(viewModelClass.isNetworkAvailable() == true){
                    try {
                        inProgresscheckUpdate()
                        if(db.lstUser.size != 0){
                            intent = Intent(this, ActivityHomePage :: class.java).apply {
                                Handler().postDelayed({
                                    startActivity(intent)
                                }, 4000L)
                            }

                            //supportFragmentManager.beginTransaction().replace(R.layout.activity_main, ActivityHomePage()).commit()

                        }else{
                            *//*intent = Intent(this, LoginActivity :: class.java).apply {
                                Handler().postDelayed({
                                    startActivity(intent)
                                }, 4000L)
                            }*//*
                            supportFragmentManager.beginTransaction().replace(android.R.id.content, LoginActivity()).commit()
                        }


                    }catch (e:Exception){}
                }else{
                    try {
                        val intent = Intent(this@MainActivity, NoSignalWifiFragment::class.java)
                        startActivity(intent)

                    }catch (e:Exception){}
                }



            }catch (e: Exception){
                Log.i("TAG", e.message.toString())
            }
        }, 3000L)
    }*/

    /*fun checkUpdate(){
        appUpdate!!.appUpdateInfo.addOnSuccessListener {
            if(it.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                && it.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)){
                appUpdate!!.startUpdateFlowForResult(it, AppUpdateType.IMMEDIATE,this, REQUEST_CODE)
            }
        }
    }*/

    /*fun inProgresscheckUpdate(){
        appUpdate!!.appUpdateInfo.addOnSuccessListener {
            if(it.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS){
                appUpdate!!.startUpdateFlowForResult(it, AppUpdateType.IMMEDIATE,this, REQUEST_CODE)
            }
        }
    }*/
}

