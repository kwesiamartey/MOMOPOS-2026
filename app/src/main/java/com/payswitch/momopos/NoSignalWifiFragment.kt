package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.snackbar.Snackbar
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.databinding.FragmentNoSignalWifiBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


class NoSignalWifiFragment : Fragment() {

    lateinit var _bind: FragmentNoSignalWifiBinding
    val bind get()  = _bind
    val viewModeling: ViewModelClass by lazy {
        ViewModelProvider(requireActivity()).get(ViewModelClass::class.java)
    }
    lateinit var db: DB

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _bind = FragmentNoSignalWifiBinding.inflate(layoutInflater)
        db = DB(requireActivity())
        bind.buttonRetryNetword.setOnClickListener {
            when(viewModeling.isNetworkAvailable()){
                true -> {
                    Log.i("internet","connected No-Internet frag ${viewModeling.isNetworkAvailable()}")
                    try {
                        if(db.lstUser.size != 0){
                          Intent(requireContext(), ActivityHomePage :: class.java).apply {
                                Handler().postDelayed({
                                    startActivity(this)
                                }, 4000L)
                            }

                            //supportFragmentManager.beginTransaction().replace(R.layout.activity_main, ActivityHomePage()).commit()

                        }else{
                            /*intent = Intent(this, LoginActivity :: class.java).apply {
                                Handler().postDelayed({
                                    startActivity(intent)
                                }, 4000L)
                            }*/
                            (activity as AppCompatActivity).supportFragmentManager.beginTransaction().replace(android.R.id.content, LoginActivity()).commit()
                        }

                    } catch (e: Exception) {
                        Log.i("TAG", e.message.toString())
                    }
                }
                else ->{
                    Log.i("internet","not connec connected No-Internet frag ${viewModeling.isNetworkAvailable()}")
                    try {
                        requireActivity().supportFragmentManager.beginTransaction().replace(android.R.id.content, NoSignalWifiFragment()).commit()
                    }catch (e:Exception){}
                }
            }
        }

        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setHasOptionsMenu(false)
        super.onViewCreated(view, savedInstanceState)
        //(activity as AppCompatActivity).supportActionBar!!.hide()
    }

}