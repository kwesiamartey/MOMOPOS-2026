package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.Api.ResettingAuthorisationCodeApi
import com.payswitch.momopos.Model.ResettingAuthorisationCodeData
import com.payswitch.momopos.Responses.ResettingAuthorisationCodeResponse
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActivityResetingVerificationBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ResettingActivityVerification : Fragment() {


    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/account/")
            .client(OkClient.okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val resettingActivityVerificationApi =
        retrofit.create(ResettingAuthorisationCodeApi::class.java)

    lateinit var _bind: ActivityResetingVerificationBinding
    val bind get() = _bind

    val viewModelClass by lazy{
        ViewModelProvider(requireActivity()).get(ViewModelClass::class.java)
    }

    var phone_number:String? = null

    var key:String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

       _bind = ActivityResetingVerificationBinding.inflate(layoutInflater)

        viewModelClass.subscriber_number.observe(viewLifecycleOwner, Observer {
            bind.resettingTxt.text = "Enter the verification code your recieved on this number " + it
            phone_number = it
        })
        viewModelClass.key.observe(viewLifecycleOwner, Observer {
            key = it
        })

        bind.resettingBtn.setOnClickListener {
            var phone_number = phone_number
            var key = key
            var rCode = bind.resettingVerificationCodeTxts.text
            bind.verifyProgressBar.visibility = View.VISIBLE
            var newResettingAuthorisationCodeData = ResettingAuthorisationCodeData()
            newResettingAuthorisationCodeData.code = rCode.toString()
            newResettingAuthorisationCodeData.phone_number = phone_number
            newResettingAuthorisationCodeData.key = key

            //Toast.makeText(requireContext(), newResettingAuthorisationCodeData.toString(), Toast.LENGTH_LONG).show()

            resettingActivityVerificationApi.reset_Authorisation_account(
                newResettingAuthorisationCodeData
            ).enqueue(object : Callback<ResettingAuthorisationCodeResponse> {
                override fun onFailure(
                    call: Call<ResettingAuthorisationCodeResponse>,
                    t: Throwable
                ) {
                    bind.verifyProgressBar.visibility = View.VISIBLE
                    Snackbar.make(
                        bind.resettingBtn,
                        t.message!!.toString(),
                        Snackbar.LENGTH_LONG
                    ).show()
                }

                override fun onResponse(
                    call: Call<ResettingAuthorisationCodeResponse>,
                    response: Response<ResettingAuthorisationCodeResponse>
                ) {
                    var mResposne = response.body()
                    Toast.makeText(requireContext(), mResposne!!.message, Toast.LENGTH_LONG).show()
                    if (response.isSuccessful) {
                        try {
                            if (mResposne!!.status!!.toString() == "200") {
                                bind.verifyProgressBar.visibility = View.INVISIBLE
                                Snackbar.make(
                                    bind.resettingBtn,
                                    mResposne!!.message!!.toString(),
                                    Snackbar.LENGTH_LONG
                                ).show()
                                requireActivity().supportFragmentManager.beginTransaction().replace(android.R.id.content, ActivityBindDevicePage()).commit()
                            } else {
                                bind.verifyProgressBar.visibility = View.INVISIBLE
                                Snackbar.make(
                                    bind.resettingBtn,
                                    mResposne!!.toString(),
                                    Snackbar.LENGTH_LONG
                                ).show()
                            }
                        } catch (e: Exception) {
                            bind.verifyProgressBar.visibility = View.INVISIBLE
                            Snackbar.make(
                                bind.resettingBtn,
                                mResposne!!.toString(),
                                Snackbar.LENGTH_LONG
                            ).show()
                        }
                    } else {

                    }
                }

            })
        }

      return bind.root
    }
}