package com.payswitch.momopos.PrinterClass

import android.app.AlertDialog
import android.app.ListActivity
import android.app.ProgressDialog
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import android.hardware.usb.UsbManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.util.DisplayMetrics
import android.view.View
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import android.widget.Button
import android.widget.ImageView
import android.widget.ListView
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import com.android.print.sdk.PrinterConstants.Connect
import com.android.print.sdk.PrinterInstance
import com.android.print.sdk.bluetooth.BluetoothPort
import com.android.print.sdk.wifi.WifiAdmin
import com.payswitch.momopos.DBHelper.DB
import com.payswitch.momopos.PrinterClass.utils.BarcodeUtils
import com.payswitch.momopos.PrinterClass.utils.CodePageUtils
import com.payswitch.momopos.PrinterClass.utils.FileUtils
import com.payswitch.momopos.PrinterClass.utils.LabelUtils
import com.payswitch.momopos.PrinterClass.utils.PrintUtils
import com.payswitch.momopos.R

class MainAct : ListActivity(), View.OnClickListener {
    private var mContext: Context? = null
    private val db: DB? = null
    private var imageView: ImageView? = null
    private var btnBluetooth: Button? = null
    private var btnWifi: Button? = null
    private var btnUsb: Button? = null
    private var offset = 0
    private var currIndex = 0 // 0--bluetooth,1--wifi,2--usb
    private var bmpW = 0
    private var showUSB // before android3.0 don't show usb
            = false
    private var mPrinter: PrinterInstance? = null
    private var printImage: Button? = null
    private var printText: Button? = null
    private var printFile: Button? = null
    private var printNote: Button? = null
    private var printBarCode: Button? = null
    private var printcustomers: Button? = null
    private var printCodePage: Button? = null
    private var printLabel: Button? = null
    private var exitApp: Button? = null
    private var helpApp: Button? = null
    private var conn_state: TextView? = null
    private var conn_address: TextView? = null
    private var conn_name: TextView? = null
    private var paperWidth_58: RadioButton? = null
    private var paperWidth_80: RadioButton? = null
    private var printer_type_remin: RadioButton? = null
    private var printer_type_styuls: RadioButton? = null
    private var is58mm = true
    private var isStylus = false
    private var dialog: ProgressDialog? = null
    private val v1: View? = null
    private var bt_mac: String? = null
    private var bt_name: String? = null
    private var wifi_mac: String? = null
    private var wifi_name: String? = null
    private val userName: String? = null
    @RequiresApi(api = Build.VERSION_CODES.N)
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //v1=getLayoutInflater().inflate( R.layout.activity_main, null );
        setContentView(R.layout.activity_main1)
        showUSB = Build.VERSION.SDK_INT > Build.VERSION_CODES.GINGERBREAD_MR1 //对于SDK小于2.3的版本不显示USB界面
        mContext = this
        InitView() //初始化界面
        InitImageView()
        FileUtils().createFile(this) //向SD卡上写入打印文件
        ExitApplication.getInstance().addActivity(this) //退出功能
        intent = getIntent()

        openConn()

    }

    private fun InitView() {
        paperWidth_58 = findViewById<View>(R.id.width_58mm) as RadioButton
        paperWidth_58!!.setOnClickListener(this)
        paperWidth_80 = findViewById<View>(R.id.width_80mm) as RadioButton
        paperWidth_80!!.setOnClickListener(this)
        printer_type_remin = findViewById<View>(R.id.type_remin) as RadioButton
        printer_type_remin!!.setOnClickListener(this)
        printer_type_styuls = findViewById<View>(R.id.type_styuls) as RadioButton
        printer_type_styuls!!.setOnClickListener(this)
        printText = findViewById<View>(R.id.btnPrintText) as Button
        printText!!.setOnClickListener(this)
        printFile = findViewById<View>(R.id.btnPrintFile) as Button
        printFile!!.setOnClickListener(this)
        printBarCode = findViewById<View>(R.id.btnPrintBarCode) as Button
        printBarCode!!.setOnClickListener(this)
        printImage = findViewById<View>(R.id.btnPrintImage) as Button
        printImage!!.setOnClickListener(this)
        printNote = findViewById<View>(R.id.btnPrintNote) as Button
        printNote!!.setOnClickListener(this)
        printCodePage = findViewById<View>(R.id.btnPrintCodePage) as Button
        printcustomers = findViewById<View>(R.id.btnPrintcustomer) as Button
        printCodePage!!.setOnClickListener(this)
        printLabel = findViewById<View>(R.id.btnPrintBiaoqian) as Button
        printLabel!!.setOnClickListener(this)
        exitApp = findViewById<View>(R.id.btnExit) as Button
        exitApp!!.setOnClickListener(this)
        helpApp = findViewById<View>(R.id.btnHelp) as Button
        helpApp!!.setOnClickListener(this)
        conn_state = findViewById<View>(R.id.connect_state) as TextView
        conn_state!!.setOnClickListener(this)
        conn_name = findViewById<View>(R.id.connect_name) as TextView
        conn_name!!.setOnClickListener(this)
        conn_address = findViewById<View>(R.id.connect_address) as TextView
        conn_address!!.setOnClickListener(this)
        btnBluetooth = findViewById<View>(R.id.btnBluetooth) as Button
        btnBluetooth!!.setOnClickListener(this)
        btnWifi = findViewById<View>(R.id.btnWifi) as Button
        btnWifi!!.setOnClickListener(this)
        btnUsb = findViewById<View>(R.id.btnUsb) as Button
        if (showUSB) {
            btnUsb!!.setOnClickListener(this)
        } else {
            btnUsb!!.visibility = View.GONE
        }
        dialog = ProgressDialog(mContext)
        dialog!!.setProgressStyle(ProgressDialog.STYLE_SPINNER)
        dialog!!.setTitle("Connecting...")
        dialog!!.setMessage("Please Wait...")
        dialog!!.isIndeterminate = true
        dialog!!.setCancelable(false)
        setTitleTextColor(0)
    }

    private fun updateButtonState() {
        if (!isConnected) {
            conn_address!!.setText(R.string.no_conn_address)
            conn_state!!.setText(R.string.connect)
            conn_name!!.setText(R.string.no_conn_name)
        } else {
            if (currIndex == 0) {
                if (bt_mac != null && bt_mac != "") {
                    conn_address!!.text =
                        mContext!!.resources.getString(R.string.str_address) + bt_mac
                    conn_state!!.setText(R.string.disconnect)
                    conn_name!!.text = mContext!!.resources.getString(R.string.str_name) + bt_name
                } else if (bt_mac == null) {
                    bt_mac = BluetoothPort.getmDeviceAddress()
                    bt_name = BluetoothPort.getmDeviceName()
                    conn_address!!.text =
                        mContext!!.resources.getString(R.string.str_address) + bt_mac
                    conn_state!!.setText(R.string.disconnect)
                    conn_name!!.text = mContext!!.resources.getString(R.string.str_name) + bt_name
                }
            } else if (currIndex == 1) {
                conn_address!!.text =
                    mContext!!.resources.getString(R.string.str_address) + wifi_mac
                conn_state!!.setText(R.string.disconnect)
                conn_name!!.text = mContext!!.resources.getString(R.string.str_name) + wifi_name
            } else if (currIndex == 2) {
                conn_address!!.text = mContext!!.resources.getString(R.string.disconnect)
                conn_state!!.setText(R.string.disconnect)
                conn_name!!.text = mContext!!.resources.getString(R.string.disconnect)
            }
        }
        btnBluetooth!!.isEnabled = !isConnected
        btnWifi!!.isEnabled = !isConnected
        btnUsb!!.isEnabled = !isConnected
        printText!!.isEnabled = isConnected
        printBarCode!!.isEnabled = isConnected
        printImage!!.isEnabled = isConnected
        printNote!!.isEnabled = isConnected
        printFile!!.isEnabled = isConnected
        printCodePage!!.isEnabled = isConnected
        printLabel!!.isEnabled = isConnected
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent) {
        when (requestCode) {
            CONNECT_DEVICE -> if (resultCode == RESULT_OK) {
                if (currIndex == 0) {
                    bt_mac = data.extras!!.getString(BluetoothDeviceList.EXTRA_DEVICE_ADDRESS)
                    bt_name = data.extras!!.getString(BluetoothDeviceList.EXTRA_DEVICE_NAME)
                    dialog!!.show()
                    Thread { myOpertion!!.open(data) }.start()
                } else if (currIndex == 2) {
                    myOpertion!!.open(data)
                } else if (currIndex == 1) {
                    wifi_mac = data.getStringExtra("ip_address")
                    wifi_name = data.extras!!.getString("device_name")
                    if (wifi_mac != "" && wifi_mac != null) {
                        myOpertion!!.open(data)
                        dialog!!.show()
                    } else {
                        mHandler.obtainMessage(Connect.FAILED).sendToTarget()
                    }
                }
            }
            ENABLE_BT -> if (resultCode == RESULT_OK) {
                myOpertion!!.chooseDevice()
            } else {
                Toast.makeText(this, R.string.bt_not_enabled,
                    Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun InitImageView() {
        imageView = findViewById<View>(R.id.cursor) as ImageView
        val dm = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(dm)
        val screenW = dm.widthPixels
        bmpW = BitmapFactory.decodeResource(resources, R.drawable.slide1)
            .width
        offset =
            (screenW / if (btnUsb!!.visibility == View.VISIBLE) 3 else 2 - bmpW - 4) / 2 // ����ƫ��,�����4��}�߱߾�
        val matrix = Matrix()
        matrix.postTranslate(offset.toFloat(), 0f)
        imageView!!.imageMatrix = matrix
    }

    fun onPageSelected(view: View) {
        val index: Int
        index = if (view === btnBluetooth) {
            0
        } else if (view === btnWifi) {
            1
        } else {
            2
        }
        val one = offset * 2 + bmpW
        val animation: Animation = TranslateAnimation((one * currIndex).toFloat(), (one
                * index).toFloat(), 0F, 0F)
        currIndex = index
        animation.fillAfter = true
        animation.duration = 300
        imageView!!.startAnimation(animation)
        setTitleTextColor(index)
    }

    private fun setTitleTextColor(index: Int) {
        when (index) {
            0 -> {
                btnBluetooth!!.setTextColor(Color.BLUE)
                btnWifi!!.setTextColor(Color.BLACK)
                btnUsb!!.setTextColor(Color.BLACK)
            }
            1 -> {
                btnBluetooth!!.setTextColor(Color.BLACK)
                btnWifi!!.setTextColor(Color.BLUE)
                btnUsb!!.setTextColor(Color.BLACK)
            }
            2 -> {
                btnBluetooth!!.setTextColor(Color.BLACK)
                btnWifi!!.setTextColor(Color.BLACK)
                btnUsb!!.setTextColor(Color.BLUE)
            }
            else -> {
            }
        }
        updateButtonState()
    }

    private fun openConn() {
        if (!isConnected) {
            when (currIndex) {
                0 ->{
                    /*myOpertion = BluetoothOperation(this@MainAct, mHandler)
                    (myOpertion as BluetoothOperation).chooseDevice() */

                    AlertDialog.Builder(this).setTitle("Printer not connected")
                    .setCancelable(false)
                    .setPositiveButton(R.string.yesconn) { arg0, arg1 ->
                        try {
                            myOpertion = BluetoothOperation(this@MainAct, mHandler)
                            val context = mContext
                            if (context != null) {
                                (myOpertion as BluetoothOperation).btAutoConn(context, mHandler)
                            }
                        } catch (E: Exception) {
                            Toast.makeText(mContext,
                                "\$E Printer not found search again",
                                Toast.LENGTH_LONG).show()
                        }
                    }
                    .setNegativeButton(R.string.str_resel) { dialog, which ->
                        myOpertion = BluetoothOperation(this@MainAct, mHandler)
                        (myOpertion as BluetoothOperation).chooseDevice()
                    }
                    .show()
                }
                1 -> {
                    val mWifi = applicationContext.getSystemService(WIFI_SERVICE) as WifiManager
                    if (!mWifi.isWifiEnabled) {
                        mWifi.isWifiEnabled = true
                    }
                    val wifiInfo = mWifi.connectionInfo
                    wifi_name = wifiInfo.ssid
                    val content: String
                    if (wifi_name != null && wifi_name != "") {
                        content =
                            mContext!!.resources.getString(R.string.str_wifi_now) + "" + wifi_name + "。"
                        val dhcpinfo = mWifi.dhcpInfo
                        val mWifiAdmin = WifiAdmin(this@MainAct)
                        wifi_mac = mWifiAdmin.intToIp(dhcpinfo.serverAddress)
                    } else {
                        content = mContext!!.resources.getString(R.string.str_wifi_no)
                    }
                    AlertDialog.Builder(this).setTitle(R.string.str_message)
                        .setMessage(content)
                        .setPositiveButton(R.string.yesconn) { arg0, arg1 ->
                            if (wifi_name != null && wifi_name != "") {
                                myOpertion = WifiOperation(this@MainAct, mHandler)
                                val intent = Intent()
                                intent.putExtra("ip_address", wifi_mac)
                                (myOpertion as WifiOperation).open(intent)
                            } else {
                                Toast.makeText(mContext, R.string.str_wifi_no, Toast.LENGTH_LONG)
                                    .show()
                            }
                        }
                        .setNegativeButton(R.string.str_resel) { dialog, which ->
                            myOpertion = WifiOperation(this@MainAct, mHandler)
                            (myOpertion as WifiOperation).chooseDevice()
                        }
                        .show()
                }
                2 -> AlertDialog.Builder(this).setTitle(R.string.str_message)
                    .setMessage(R.string.str_connlast)
                    .setPositiveButton(R.string.yesconn) { arg0, arg1 ->
                        myOpertion = UsbOperation(this@MainAct, mHandler)
                        val manager = getSystemService(USB_SERVICE) as UsbManager
                        (myOpertion as UsbOperation).usbAutoConn(manager)
                    }
                    .setNegativeButton(R.string.str_resel) { dialog, which ->
                        myOpertion = UsbOperation(this@MainAct, mHandler)
                        (myOpertion as UsbOperation).chooseDevice()
                    }
                    .show()
                else -> {
                }
            }
        } else {
            myOpertion!!.close()
            myOpertion = null
            mPrinter = null
        }
    }

    private val mHandler: Handler = object : Handler() {
        override fun handleMessage(msg: Message) {
            when (msg.what) {
                Connect.SUCCESS -> {
                    isConnected = true
                    mPrinter = myOpertion!!.printer
                }
                Connect.FAILED -> {
                    isConnected = false
                    Toast.makeText(mContext, R.string.conn_failed,
                        Toast.LENGTH_SHORT).show()
                }
                Connect.CLOSED -> {
                    isConnected = false
                    Toast.makeText(mContext, "${R.string.conn_closed} Search printer again", Toast.LENGTH_SHORT)
                        .show()
                }
                Connect.NODEVICE -> {
                    isConnected = false
                    Toast.makeText(mContext, "${R.string.conn_no} Search printer again", Toast.LENGTH_SHORT)
                        .show()
                }
                else -> {
                }
            }
            updateButtonState()
            if (dialog != null && dialog!!.isShowing) {
                dialog!!.dismiss()
            }
        }
    }

    override fun onClick(view: View) {
        if (view === conn_state || view === conn_address || view === conn_name) {
            openConn()
        } else if (view === btnBluetooth || view === btnWifi || view === btnUsb) {
            onPageSelected(view)
        } else if (view === printText) {
            PrintUtils.printText(mContext!!.resources, mPrinter)
        } else if (view === printNote) {
            PrintUtils.printNote(mContext!!.resources, mPrinter, is58mm,
                intent!!.getStringExtra("reason").toString(),
                intent!!.getStringExtra("description").toString(),
                intent!!.getStringExtra("merchant_id").toString(),
                intent!!.getStringExtra("netork_operator").toString(),
                intent!!.getStringExtra("subscriber_number").toString(),
                intent!!.getStringExtra("transaction_id").toString(),
                intent!!.getStringExtra("amount").toString(),
                intent!!.getStringExtra("name").toString(),
                intent!!.getStringExtra("time").toString()
            )
        } else if (view === printBarCode) {
            BarcodeUtils().selectBarCode(
                this,
                mPrinter,
                intent!!.getStringExtra("reason"),
                intent!!.getStringExtra("description"),
                intent!!.getStringExtra("merchant_id"),
                intent!!.getStringExtra("netork_operator"),
                intent!!.getStringExtra("subscriber_number"),
                intent!!.getStringExtra("transaction_id"),
                intent!!.getStringExtra("amount"),
                intent!!.getStringExtra("name"),

            )
        } else if (view === printImage) {
            BarcodeUtils().selectBarCodes(
                this,
                mPrinter,
                intent!!.getStringExtra("reason"),
                intent!!.getStringExtra("description"),
                intent!!.getStringExtra("merchant_id"),
                intent!!.getStringExtra("netork_operator"),
                intent!!.getStringExtra("subscriber_number"),
                intent!!.getStringExtra("transaction_id"),
                intent!!.getStringExtra("amount"),
                intent!!.getStringExtra("name")
            )

            //Toast.makeText(this, "Heello", Toast.LENGTH_SHORT).show();
        } else if (view === printLabel) {
            AlertDialog.Builder(this).setTitle(R.string.str_message)
                .setMessage(R.string.note_label)
                .setPositiveButton(R.string.print) { arg0, arg1 -> LabelUtils().printLabel(mPrinter) }
                .setNegativeButton(R.string.button_back) { dialog, which -> }
                .show()
        } else if (view === printCodePage) {
            CodePageUtils().selectCodePage(this, mPrinter)
        } else if (view === helpApp) {
            val it = Intent()
            it.setClass(this, HelpActivity::class.java)
            startActivity(it)
        } else if (view === exitApp) {
            onBackPressed()
            //ExitApplication.getInstance().exit();
            /*val it = Intent(this, His::class.java)
            startActivity(it)*/
        } else if (view === paperWidth_58 || view === paperWidth_80) {
            is58mm = view === paperWidth_58
            paperWidth_58!!.isChecked = is58mm
            paperWidth_80!!.isChecked = !is58mm
        } else if (view === printer_type_remin || view === printer_type_styuls) {
            isStylus = view === printer_type_remin
            printer_type_remin!!.isChecked = isStylus
            printer_type_styuls!!.isChecked = !isStylus
        } else if (view === printFile) {
            FileUtils().selectFile(this, v1)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onListItemClick(l: ListView, v: View, position: Int, id: Long) {
        FileUtils().printFile(position, this, mPrinter)
    }

    override fun onStop() {
        super.onStop()
        if (myOpertion != null) {
            myOpertion!!.close()
        }
    }

    companion object {
        private var isConnected = false
        protected var myOpertion: IPrinterOpertion? = null
        const val CONNECT_DEVICE = 1
        const val ENABLE_BT = 2
    }
}