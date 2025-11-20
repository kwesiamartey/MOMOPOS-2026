package com.payswitch.momopos

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.payswitch.momopos.Common.Common
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.databinding.ActivityIncludeAppVersionLayoutBinding
import com.payswitch.momopos.databinding.ActivityTransferMoneyBinding

class ActivityTransferMoney :AppCompatActivity() {

    lateinit var _bind: ActivityTransferMoneyBinding

    val bind get() = _bind

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _bind =  ActivityTransferMoneyBinding.inflate(layoutInflater)

        setContentView(bind.root)

        checkForUserPinCode()


        bind.back.btnBack.setOnClickListener {
            val inten = Intent(this, ActivityHomePage :: class.java)
            startActivity(inten)
        }
        bind.apply {
            val common = Common()
            common.clickable(this@ActivityTransferMoney, ACB, "ACB", "Access Bank LTD")
            common.clickable(this@ActivityTransferMoney, SCB, "SCB", "Standard Chartered Bank")
            common.clickable(this@ActivityTransferMoney, BCY, "BCY", "Barclays Bank")
            common.clickable(this@ActivityTransferMoney, GCB, "GCB", "Ghana Commercial Bank")
            common.clickable(this@ActivityTransferMoney, FAB, "FAB", "First Atlantic Bank")
            common.clickable(this@ActivityTransferMoney, NIB, "NIB", "National Investment Bank")
            common.clickable(this@ActivityTransferMoney, ADB, "ADB", "Agricultural Development Bank")
            common.clickable(this@ActivityTransferMoney, UMB, "UMB", "Universal Merchant Bank")
            common.clickable(this@ActivityTransferMoney, SGG, "SGG", "Societe Generale")
            common.clickable(this@ActivityTransferMoney, HFC, "HFC", "HFC Bank")
            common.clickable(this@ActivityTransferMoney, ZEN, "ZEN", "Zenith Bank")
            common.clickable(this@ActivityTransferMoney, ECO, "ECO", "Ecobank Ghana")
            common.clickable(this@ActivityTransferMoney, CAL, "CAL", "CAL Bank")
            common.clickable(this@ActivityTransferMoney, UTB, "UTB", "UT Bank")
            common.clickable(this@ActivityTransferMoney, PRD, "PRD", "Prudential Bank")
            common.clickable(this@ActivityTransferMoney, STB, "STB", "Stanbic Bank")
            common.clickable(this@ActivityTransferMoney, FBN, "FBN", "FBN Bank Ghana")
            common.clickable(this@ActivityTransferMoney, BOF, "BOF", "Bank Of Africa")
            common.clickable(this@ActivityTransferMoney, UNB, "UNB", "Unibank Ghana")
            common.clickable(this@ActivityTransferMoney, GTB, "GTB", "Guaranty Trust Bank")
            common.clickable(this@ActivityTransferMoney, FDL, "FDL", "Fidelity Bank")
            common.clickable(this@ActivityTransferMoney, BSI, "BSI", "BSIC Ghana")
            common.clickable(this@ActivityTransferMoney, UBA, "UBA", "United Bank Of Africa")
            common.clickable(this@ActivityTransferMoney, ENB, "ENB", "Energy Bank")
            common.clickable(this@ActivityTransferMoney, TRB, "TRB", "The Royal Bank")
            common.clickable(this@ActivityTransferMoney, GNB, "GNB", "GN Bank")
            common.clickable(this@ActivityTransferMoney, CBG, "CBG", "Capital Bank")
            common.clickable(this@ActivityTransferMoney, APB, "APB", "ARB Apex Bank Ltd")
            common.clickable(this@ActivityTransferMoney, GOB, "GOB", "Bank of Ghana")
            common.clickable(this@ActivityTransferMoney, BOB, "BOB", "Bank of Baroda")
        }
    }

    fun checkForUserPinCode(){
        val db = DB(this)
        val pin = db.lstUser[0].APP_USER_PIN!!.toString()
        if(pin == "1"){

        }else{
            val intent = Intent(this, ActivitySetPinCode::class.java)
            startActivity(intent)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        super.onBackPressed()
        onBackPressed()
    }
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}