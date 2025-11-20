package com.payswitch.momopos

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Api.RegisterApi
import com.payswitch.momopos.Model.RegisterData
import com.payswitch.momopos.Responses.ResgisterResponse
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityRegistrationBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.lang.Exception

class Registration : AppCompatActivity() {

    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/")
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val registerApi = retrofit.create(RegisterApi::class.java)


    lateinit var _bind: ActivityRegistrationBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        _bind = ActivityRegistrationBinding.inflate(layoutInflater)

        setContentView(bind.root)


        bind.apply {

            registerBtn.setOnClickListener {
                registerProgressBar.visibility = View.VISIBLE
                val newRegisterData = RegisterData()
                var phone_number = intent.getStringExtra("phone_number")
                var fullname = txtFullname.text.toString() + " Momopos"
                newRegisterData!!.phone_number = phone_number
                newRegisterData!!.fullname = fullname!!.toString()
                registerApi.resgister(newRegisterData)
                    .enqueue(object : Callback<ResgisterResponse> {
                        override fun onFailure(call: Call<ResgisterResponse>, t: Throwable) {
                            Toast.makeText(
                                this@Registration,
                                t.message + "Try again",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        override fun onResponse(
                            call: Call<ResgisterResponse>,
                            response: Response<ResgisterResponse>,
                        ) {
                            var mResponse = response.body()

                            response.body()?.let {
                                if (response.isSuccessful) {
                                    if(mResponse!!.status == 411){
                                        val dialogue = AlertDialog.Builder(this@Registration)
                                        dialogue.setTitle("Error registering")
                                        dialogue.setMessage("${mResponse.message} \n or Call this number for verification (0508984777)")
                                        dialogue.setNegativeButton("Close"){_,_->
                                            registerProgressBar.visibility = View.GONE
                                            val intentR = Intent(this@Registration, LoginActivity::class.java)
                                            startActivity(intentR)
                                        }
                                    }else{
                                        Handler(Looper.myLooper()!!).postDelayed({
                                            registerProgressBar.visibility = View.GONE
                                            val intentR = Intent(this@Registration, ActivityFinishedRegistration::class.java)
                                            startActivity(intentR)
                                        }, 3000L)
                                    }
                                    /*when (mResponse!!.message) {
                                        "Registration successfully" -> {
                                            try {

                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    this@Registration,
                                                    e.message,
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                        }
                                        "Error occur while signing up user" -> {
                                            Toast.makeText(
                                                this@Registration,
                                                "Error occur while signing up user",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                        else -> {
                                            Toast.makeText(
                                                this@Registration,
                                                mResponse.message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }*/
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}