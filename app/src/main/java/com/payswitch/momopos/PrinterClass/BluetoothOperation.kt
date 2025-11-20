package com.payswitch.momopos.PrinterClass

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.os.Handler
import androidx.core.app.ActivityCompat
import com.android.print.sdk.PrinterConstants.Connect
import com.android.print.sdk.PrinterInstance
import com.android.print.sdk.bluetooth.BluetoothPort
import com.android.print.sdk.util.Utils
import com.payswitch.momopos.PrinterClass.BluetoothDeviceList

class BluetoothOperation(context: Context, handler: Handler) : IPrinterOpertion {
    private val adapter: BluetoothAdapter
    private val mContext: Context
    private val mDevice: BluetoothDevice? = null
    private var mHandler: Handler? = null
    private var mPrinter: PrinterInstance? = null
    private val filter: IntentFilter
    private var mac: String? = null

    override fun open(data: Intent) {
        mac = data.extras!!.getString(BluetoothDeviceList.EXTRA_DEVICE_ADDRESS)
        mPrinter = BluetoothPort().btConnnect(mContext, mac, adapter, mHandler)
        Utils.saveBtConnInfo(mContext, mac)
    }

    override fun btAutoConn(context: Context, mHandler: Handler) {
        mPrinter = BluetoothPort().btAutoConn(context, adapter, mHandler)
        if (mPrinter == null) {
            mHandler.obtainMessage(Connect.NODEVICE).sendToTarget()
        }
    }

    override fun close() {
        if (mPrinter != null) {
            mPrinter!!.closeConnection()
            mPrinter = null
        }
        if (hasRegDisconnectReceiver) {
            mContext.unregisterReceiver(myReceiver)
            hasRegDisconnectReceiver = false
        }
    }

    override fun getPrinter(): PrinterInstance {
        if (mPrinter != null && mPrinter!!.isConnected) {
            if (!hasRegDisconnectReceiver) {
                mContext.registerReceiver(myReceiver, filter)
                hasRegDisconnectReceiver = true
            }
        }
        return mPrinter!!
    }

    var myReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            val device = intent
                .getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
            if (action == BluetoothDevice.ACTION_ACL_DISCONNECTED) {
                if (device != null && mPrinter != null && mPrinter!!.isConnected && device == mDevice) {
                    close()
                }
                mHandler!!.obtainMessage(Connect.CLOSED).sendToTarget()
            }
        }
    }

    override fun chooseDevice() {
        if (!adapter.isEnabled) {
            val enableIntent = Intent(
                BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (ActivityCompat.checkSelfPermission(
                    mContext,
                    Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // TODO: Consider calling
                //    ActivityCompat#requestPermissions
                // here to request the missing permissions, and then overriding
                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                //                                          int[] grantResults)
                // to handle the case where the user grants the permission. See the documentation
                // for ActivityCompat#requestPermissions for more details.
                return
            }
            (mContext as Activity).startActivityForResult(enableIntent,
                MainAct.ENABLE_BT)
        } else {
            val intent = Intent(mContext, BluetoothDeviceList::class.java)
            (mContext as Activity).startActivityForResult(intent,
                MainAct.CONNECT_DEVICE)
        }
    }

    override fun usbAutoConn(manager: UsbManager) {}

    companion object {
        var hasRegDisconnectReceiver: Boolean = false
    }

    init {
        adapter = BluetoothAdapter.getDefaultAdapter()
        mContext = context
        mHandler = handler
        filter = IntentFilter()
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        mContext.registerReceiver(myReceiver, filter)
        hasRegDisconnectReceiver = true
    }
}