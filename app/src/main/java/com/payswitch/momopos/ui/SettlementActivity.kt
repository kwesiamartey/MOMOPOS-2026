package com.payswitch.momopos.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.lifecycle.ViewModelProvider
import com.payswitch.momopos.ActivityHomePage
import com.payswitch.momopos.R
import com.payswitch.momopos.SuccessfullyCardTransaction
import com.payswitch.momopos.ViewModel.ViewModelClass
import com.payswitch.momopos.base.BaseActivity
import com.payswitch.momopos.constants.Constants
import com.payswitch.momopos.room.entity.TransactionEntity
import com.vanstone.vm20sdk.api.*
import com.vanstone.vm20sdk.struct.COMMON_PPSE_STATUS
import com.vanstone.vm20sdk.struct.EMV_APPLIST
import com.vanstone.vm20sdk.struct.PAYPASS_APPLIST
import com.vanstone.vm20sdk.struct.PAYWAVE_APPLIST
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

class SettlementActivity : BaseActivity() {

    val viewModelClass by lazy {
        ViewModelProvider(this).get(ViewModelClass::class.java)
    }
    var ble_name: TextView? = null
    var ble_addr: TextView? = null
    var amount_info: TextView? = null
    var proc_info: TextView? = null
    private fun showMsg(msg: String) {
        Handler(this.mainLooper).post { proc_info!!.append(msg) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        //ble_name.text = findViewById(R.id.ble_name)
        //ble_addr.text = findViewById(R.id.ble_addr)
        //amount_info.text = findViewById(R.id.amount_info)
        //proc_info.text = findViewById(R.id.proc_info)
        ble_name!!.setText(Constants.device_name)
        ble_addr!!.setText(Constants.device_mac)
        val convertMoneyToDouble = intent.getStringExtra("Amount")!!.toDouble()
        amount_info!!.setText(convertMoneyToDouble.toString()+"0")
        proc_info!!.setText("")
        Thread {
            var ret: Int
            SystemApi.setMacAddr(Constants.device_mac)
            CommonApi.Common_Init_Api()
            EmvApi.EMV_Init_Api()
            PaypassApi.PayPass_Init_Api()
            PaywaveApi.PayWave_Init_Api()
            EmvApi.EMV_ClearApp_Api()
            val app = EMV_APPLIST()
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x03, 0x10, 0x10),
                0,
                app.AID,
                0,
                7)
            app.AidLen = 7
            EmvApi.EMV_AddApp_Api(app)
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x04), 0, app.AID, 0, 5)
            app.AidLen = 5
            EmvApi.EMV_AddApp_Api(app)
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x03, 0x33), 0, app.AID, 0, 5)
            app.AidLen = 5
            EmvApi.EMV_AddApp_Api(app)
            PaywaveApi.PayWave_ClearApp_Api()
            val app1 = PAYWAVE_APPLIST()
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x03), 0, app1.AID, 0, 5)
            app1.AidLen = 5
            val i = PaywaveApi.PayWave_AddApp_Api(app1)
            Log.v("PaywaveApi", i.toString() + "")
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x03, 0x10, 0x10),
                0,
                app1.AID,
                0,
                5)
            app1.AidLen = 7
            val i1 = PaywaveApi.PayWave_AddApp_Api(app1)
            Log.v("PaywaveApi", i1.toString() + "")
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x03, 0x10),
                0,
                app1.AID,
                0,
                5)
            app1.AidLen = 6
            val i2 = PaywaveApi.PayWave_AddApp_Api(app1)
            Log.v("PaywaveApi", i2.toString() + "")
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x03, 0x10, 0x02),
                0,
                app1.AID,
                0,
                5)
            app1.AidLen = 7
            val i3 = PaywaveApi.PayWave_AddApp_Api(app1)
            Log.v("PaywaveApi", i3.toString() + "")
            PaypassApi.PayPass_ClearApp_Api()
            val app2 = PAYPASS_APPLIST()
            System.arraycopy(byteArrayOf(0xA0.toByte(), 0x00, 0x00, 0x00, 0x04), 0, app2.AID, 0, 5)
            app2.AidLen = 5
            app2.KernelID = 0x02
            app2.KernelConfig = 0x20
            PaypassApi.PayPass_AddApp_Api(app2)
            LcdApi.LedLightOff_Api(0x0F)
            LcdApi.LedLightOn_Api(0x01)
            SystemApi.Beep_Api(0)
            showMsg("Please swipe/insert/tap card...\n")
            LcdApi.ScrCls_Api()
            LcdApi.ScrDisp_Api(0, 0, "Transaction Amount:", 0x08)
            LcdApi.ScrDisp_Api(1, 0, amount_info!!.getText().toString(), 0x08)
            LcdApi.ScrDisp_Api(2, 0, "Swipe/Insert/Tap card", 0x08)
            MagCardApi.MagOpen_Api()
            PiccApi.PiccOpen_Api()
            var cardType = 0
//                    while (true) {
//                    int i = KeyApi.GetKey_Api();
//                    Log.v("GetKey_Api", "GetKey_Api = " + i );
//                    if (i == 0x1B)
//                        break;
//
//                    if (MagCardApi.MagSwiped_Api() == 0x00) {
//                        cardType = 1;
//                        break;
//                    }
//
//                    if (IcApi.IccDetect_Api(0) == 0) {
//                        cardType = 2;
//                        break;
//                    }
//
//                    byte[] p1 = new byte[16];
//                    byte[] p2 = new byte[128];
//                    if (PiccApi.PiccCheck_Api(0, p1, p2) == 0) {
//                        cardType = 3;
//                        break;
//                    }
//                }
            val dataOut = ByteArray(128)
            ret = CardApi.DetectCardEvent_Api(0x02 or 0x04 or 0x08, 60 * 1000, dataOut)
            cardType = if (ret == 0x02) {
                1
            } else if (ret == 0x04) {
                2
            } else if (ret == 0x08) {
                3
            } else {
                -1
            }
            if (cardType != 3) {
                PiccApi.PiccClose_Api()
            }
            LcdApi.LedLightOn_Api(0x02)
            ret = if (cardType == 1) {
                ProcMagTrans()
            } else if (cardType == 2) {
                ProcICCTrans()
            } else if (cardType == 3) {
                ProcPICCTrans()
            } else {
                -1
            }
            LcdApi.LedLightOff_Api(0x0F)
            if (ret == 0) {
                LcdApi.LedLightOn_Api(0x04)
                LcdApi.ScrCls_Api()
                LcdApi.ScrDisp_Api(1, 0, "Transaction Approved!", 0x08)
                showMsg("Transaction Approved!\n")
                SystemApi.Beep_Api(1)

                GlobalScope.launch(Dispatchers.IO) {
                    val transactionEntity = TransactionEntity(
                        fName = "Emmanuel Sackey kyere",
                        status = "Approved",
                        code = "Transaction approved",
                        reason = "${getIntent().getStringExtra("Amount")!!.toInt()}",
                        amount = "000",
                        processing_code = "000000000000",
                        transaction_id = "Payment made from visa/master card",
                        desc = "12345678903456",
                        subscriber_number = "Card",
                        r_switch= "Merchant id here",
                        merchant_id = "Date goes here",
                        date = "Date goes here",
                        time = "Time goes here"
                    )

                    viewModelClass.insertIntoRepo(transactionEntity)
                }

                val intent = Intent(this@SettlementActivity, SuccessfullyCardTransaction::class.java)
                intent.putExtra("Amount", getIntent().getStringExtra("Amount")!!.toInt())
                startActivity(intent)
                try {
                    Thread.sleep(2000)
                } catch (e: Exception) {
                }
                EventBus.getDefault().post("0")
            } else if (ret == -1) {
                LcdApi.ScrCls_Api()
                LcdApi.ScrDisp_Api(1, 0, "Transaction Canceled!", 0x08)
                showMsg("Transaction Canceled!\n")
                SystemApi.Beep_Api(1)
                SystemApi.Beep_Api(1)
                try {
                    Thread.sleep(2000)
                    val intent = Intent(this@SettlementActivity, ActivityHomePage::class.java)
                    startActivity(intent)
                    } catch (e: Exception) {
                }
                finish()
            } else if (ret == -2) {
                LcdApi.LedLightOn_Api(0x08)
                LcdApi.ScrCls_Api()
                LcdApi.ScrDisp_Api(1, 0, "Transaction Failed!", 0x08)
                showMsg("Transaction Failed!\n")
                SystemApi.Beep_Api(1)
                SystemApi.Beep_Api(1)
                SystemApi.Beep_Api(1)
                try {
                    Thread.sleep(2000)
                    val intent = Intent(this@SettlementActivity, ActivityHomePage::class.java)
                    startActivity(intent)
                } catch (e: Exception) {
                }
                finish()
            }
            SystemApi.BackToMainMenu_Api()
            LcdApi.LedLightOff_Api(0x0F)
            finish()
        }.start()
    }

    private fun ProcMagTrans(): Int {
        var ret: Int
        LcdApi.ScrCls_Api()
        LcdApi.ScrDisp_Api(1, 0, "Processing...", 0x08)
        val buf = ByteArray(256)
        val len = ShortArray(2)
        ret = MagCardApi.MagRead_Api(buf, len)
        if (ret != 0x31) {
            showMsg("Read Card Error!\n")
            return -2
        }
        val track2 = Bcd2Asc(buf, 1, buf[0]
            .toInt())
        val PAN = track2.split("D".toRegex()).toTypedArray()
        ret = ConfirmPAN(PAN[0])
        if (ret != 0) return ret
        ret = GetPIN(PAN[0], amount_info!!.text.toString())
        return ret
    }

    private fun ProcICCTrans(): Int {
        var ret: Int
        val buf = ByteArray(256)
        val len = IntArray(2)
        showMsg("Processing...\n")
        LcdApi.ScrCls_Api()
        LcdApi.ScrDisp_Api(1, 0, "Processing...", 0x08)
        CommonApi.Common_SetIcCardType_Api(1.toByte(), 0.toByte())
        EmvApi.EMV_Clear_Api()
        ret = EmvApi.EMV_SelectApp_Api(0, 1)
        if (ret == 0) ret = EmvApi.EMV_InitApp_Api()
        if (ret == 0) ret = EmvApi.EMV_ReadAppData_Api()
        if (ret != 0) {
            if (ret == -4) showMsg("No VISA/MasterCard/CUP APP!\n") else showMsg("Read Card Error!\n")
            return -2
        }
        var PAN: String
        ret = CommonApi.Common_GetTLV_Api(0x5A, buf, len)
        if (ret == 0) {
            PAN = Bcd2Asc(buf, 0, len[0])
            if (PAN[PAN.length - 1] == 'F') PAN = PAN.substring(0, PAN.length - 1)
        } else {
            ret = CommonApi.Common_GetTLV_Api(0x57, buf, len)
            PAN = if (ret == 0) {
                val track2 = Bcd2Asc(buf, 0, len[0])
                val p = track2.split("D".toRegex()).toTypedArray()
                p[0]
            } else {
                showMsg("Read Card Error!\n")
                return -2
            }
        }
        ret = ConfirmPAN(PAN)
        if (ret != 0) return ret
        ret = GetPIN(PAN, amount_info!!.text.toString())
        return ret
    }

    private fun ProcPICCTrans(): Int {
        var ret: Int
        var V_or_M: Int
        showMsg("Processing...\n")
        LcdApi.ScrCls_Api()
        LcdApi.ScrDisp_Api(1, 0, "Processing...", 0x08)
        CommonApi.Common_SetIcCardType_Api(3.toByte(), 0.toByte())
        val p1 = ByteArray(6)
        val p2 = ByteArray(6)
        PaywaveApi.PayWave_PreProcess_Api(p1, p2)
        PaypassApi.PayPass_PreProcess_Api(p1, p2)
        val ppse = COMMON_PPSE_STATUS()
        ret = CommonApi.Common_SelectPPSE_Api(ppse)
        Log.d("PaywaveApi", ret.toString() + "")
        V_or_M = 0
        if (ret == 0) {
            ret = PaywaveApi.PayWave_SelectApp_Api(ppse)
            if (ret == -4) {
                ret = PaypassApi.PayPass_SelectApp_Api(ppse)
                V_or_M = 1
            }
        }
        val Path = IntArray(2)
        if (V_or_M == 0) {
            if (ret == 0) {
                ret = PaywaveApi.PayWave_InitApp_Api(Path)
                Log.d("paywave init app", ret.toString() + "")
            }
            if (ret == 0) {
                ret = PaywaveApi.PayWave_ReadAppData_Api()
                Log.d("read app data", ret.toString() + "")
            }
        } else {
            if (ret == 0) ret = PaypassApi.PayPass_InitApp_Api(Path)
            if (ret == 0) ret = PaypassApi.PayPass_ReadAppData_Api()
        }
        PiccApi.PiccClose_Api()
        SystemApi.Beep_Api(0)
        if (ret != 0) {
            if (ret == -4) showMsg("No VISA/MasterCard APP!\n") else showMsg("Read Card Error!\n")
            return -2
        }
        val buf = ByteArray(256)
        val len = IntArray(2)
        var PAN: String
        ret = CommonApi.Common_GetTLV_Api(0x5A, buf, len)
        if (ret == 0) {
            PAN = Bcd2Asc(buf, 0, len[0])
            if (PAN[PAN.length - 1] == 'F') PAN = PAN.substring(0, PAN.length - 1)
        } else {
            ret = CommonApi.Common_GetTLV_Api(0x57, buf, len)
            Log.d("gettlv", ret.toString() + "")
            PAN = if (ret == 0) {
                val track2 = Bcd2Asc(buf, 0, len[0])
                val p = track2.split("D".toRegex()).toTypedArray()
                p[0]
            } else {
                showMsg("Read Card Error!\n")
                return -2
            }
        }
        ret = ConfirmPAN(PAN)
        if (ret != 0) return ret
        ret = GetPIN(PAN, amount_info!!.text.toString())
        return ret
    }

    private fun ConfirmPAN(PAN: String): Int {
        var ret: Int
        showMsg("Please confirm card number\n")
        LcdApi.ScrCls_Api()
        LcdApi.ScrDisp_Api(0, 0, "Confirm card NO.:", 0x08)
        LcdApi.ScrDisp_Api(1, 0, PAN, 0x08)
        KeyApi.KBFlush_Api()
        while (true) {
            ret = KeyApi.WaitAnyKey_Api(30)
            if (ret == 0x0D) return 0 else if (ret == 0x1B) break
        }
        return -1
    }

    private fun GetPIN(PAN: String, amount: String): Int {
        val ret: Int
        showMsg("Please input PIN\n")
        LcdApi.ScrCls_Api()
        LcdApi.ScrDisp_Api(0, 0, amount, 0x08)
        LcdApi.ScrDisp_Api(1, 0, "Enter PIN:", 0x08)
        val pin = ByteArray(32)
        ret = PedApi.PEDGetPwd_Api(0, 4, 12, PAN.toByteArray(), pin, 0x01)
        return if (ret == 1 || ret == 2) -1 else 0
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    /*

    public void startConnect(View view) {
        SystemApi.setMacAddr("20:50:E1:C3:F3:5E");

        SystemApi.Beep_Api(0);
    }*/
    private fun initApi() {
        /* meixiang
        CommonApi.Common_Init_Api();
        EmvApi.EMV_Init_Api();
        EmvApi.EMV_GetParam_Api(GlobalConstants.stEmvParam);
        PaypassApi.PayPass_Init_Api();
        PaywaveApi.PayWave_Init_Api();

        EmvCommon.EmvAddAppsExp(); //add EMV AID
        EmvCommon.PayPassAddAppExp(0x00); //add paypass AID
        EmvCommon.PayWaveAddAppExp(); //add paywave AID
        EmvCommon.AddCapkExample(); //add capk
         */
    }

    private fun initView() {
        setContentLayout(R.layout.payments, this)
        setTitleText("Card Payment")
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val intent = Intent(this@SettlementActivity, ActivityHomePage::class.java)
        startActivity(intent)
        super.onBackPressed()
    }

    companion object {
        fun Bcd2Asc(bcd: ByteArray, offset: Int, len: Int): String {
            var i: Int
            var asc = ""
            i = 0
            while (i < len) {
                asc += String.format("%02X", bcd[i + offset])
                i++
            }
            return asc
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        supportActionBar!!.show()
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        supportActionBar!!.title = "Processing Card"
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home -> {
                val intent = Intent(this, HomeActivity::class.java)
                startActivity(intent)
            }
        }
        return super.onOptionsItemSelected(item)
    }
}