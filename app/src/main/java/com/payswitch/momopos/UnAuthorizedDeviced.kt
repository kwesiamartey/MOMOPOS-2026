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
import com.payswitch.momopos.Api.Authorize_Device_Api
import com.payswitch.momopos.Model.Authorize_device_data
import com.payswitch.momopos.Responses.Authorize_Device_response
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.ActtivityUnAuthorizedDevicedBinding
import com.payswitch.momopos.singleton.OkClient
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class UnAuthorizedDeviced : Fragment() {

    private val retrofit =
        Retrofit.Builder().baseUrl("https://test-mpos.theteller.net/momopos/account/")
            .client(OkClient.okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()).build()
    private val authorizedDevicedApi = retrofit.create(Authorize_Device_Api::class.java)

    lateinit var _bind:ActtivityUnAuthorizedDevicedBinding
    val bind get() = _bind

    val viewModelClass by lazy {
        ViewModelProvider(requireActivity()).get(ViewModelClass::class.java)
    }

    var phone_number:String? =null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _bind = ActtivityUnAuthorizedDevicedBinding.inflate(layoutInflater)


        viewModelClass.subscriber_number.observe(viewLifecycleOwner, Observer {
            phone_number = it
        })

        bind.authorizedDevice.setOnClickListener {
            //Toast.makeText(this, phone_number, Toast.LENGTH_LONG).show()
            bind.unauthorisedProgressBar.visibility = View.VISIBLE
            var newAuthorize_device_data = Authorize_device_data()
            newAuthorize_device_data!!.app_phone_number = phone_number
            authorizedDevicedApi.authorize(newAuthorize_device_data)
                .enqueue(object : Callback<Authorize_Device_response> {
                    override fun onFailure(call: Call<Authorize_Device_response>, t: Throwable) {
                        bind.unauthorisedProgressBar.visibility = View.INVISIBLE
                        Toast.makeText(requireContext(), t.message, Toast.LENGTH_LONG)
                            .show()
                    }

                    override fun onResponse(
                        call: Call<Authorize_Device_response>,
                        response: Response<Authorize_Device_response>
                    ) {
                        var mResponse = response.body()
                       if(response.isSuccessful){
                           if(mResponse!!.status!!.toString() =="200"){
                               try {
                                  bind. unauthorisedProgressBar.visibility = View.GONE
                                   Snackbar.make(
                                       bind.authorizedDevice,
                                       mResponse!!.message!!.toString(),
                                       Snackbar.LENGTH_LONG
                                   ).show()

                                   viewModelClass.subscriber_number.value =  phone_number
                                   viewModelClass.key.value = mResponse!!.data!!.key!!.toString()

                                   //Toast.makeText(requireContext(), viewModelClass.subscriber_number.value + viewModelClass.key.value, Toast.LENGTH_LONG ).show()

                                   requireActivity().supportFragmentManager.beginTransaction().replace(android.R.id.content, ResettingActivityVerification()).commit()

                               }catch (e : Exception){
                                   bind.unauthorisedProgressBar.visibility = View.GONE
                                   Snackbar.make(bind.authorizedDevice, e.message!!.toString(), Snackbar.LENGTH_LONG).show()
                               }
                           }else{
                               Snackbar.make(bind.authorizedDevice, mResponse.message!!.toString(), Snackbar.LENGTH_LONG).show()
                           }
                       }
                    }
                }
            )
        }
        return bind.root
    }
}