package com.payswitch.momopos.PrinterClass

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.view.View.OnCreateContextMenuListener
import android.view.Window
import android.widget.AdapterView.*
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.core.app.ActivityCompat
import com.payswitch.momopos.R

class BluetoothDeviceList : Activity() {
    // Member fields
    private var mBtAdapter: BluetoothAdapter? = null
    private var mPairedDevicesArrayAdapter: ArrayAdapter<String>? = null
    private var pairedListView: ListView? = null
    private val scanButton: Button? = null
    private var backButton: Button? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_INDETERMINATE_PROGRESS)
        setContentView(R.layout.device_list)
        setTitle(R.string.select_device)
        setResult(RESULT_CANCELED)
        initView()
    }

    @SuppressLint("MissingPermission")
    private fun initView() {
        /*scanButton = (Button) findViewById(R.id.button_scan);
		scanButton.setOnClickListener(new OnClickListener()
		{
			public void onClick(View v)
			{
				doDiscovery();
				v.setEnabled(false);
			}
		});*/
        backButton = findViewById<View>(R.id.button_bace) as Button
        backButton!!.setOnClickListener {

        }
        mPairedDevicesArrayAdapter = ArrayAdapter(this, R.layout.device_item)
        pairedListView = findViewById<View>(R.id.paired_devices) as ListView
        pairedListView!!.adapter = mPairedDevicesArrayAdapter
        pairedListView!!.onItemClickListener = mDeviceClickListener
        pairedListView!!.onItemLongClickListener = mDeviceLongClickListener
        pairedListView!!.setOnCreateContextMenuListener(mCreateContextMenuListener)
        mBtAdapter = BluetoothAdapter.getDefaultAdapter()
        val pairedDevices = mBtAdapter!!.getBondedDevices()
        if (pairedDevices.size > 0) {
            for (device in pairedDevices) {
                mPairedDevicesArrayAdapter!!.add("""${device.name} ( ${resources.getText(R.string.has_paired)} )
                ${device.address}""")
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun onStop() {
        if (mBtAdapter != null && mBtAdapter!!.isDiscovering) {
            mBtAdapter!!.cancelDiscovery()
        }
        unregisterReceiver(mReceiver)
        super.onStop()
    }

    override fun onResume() {
        val filter = IntentFilter()
        filter.addAction(BluetoothDevice.ACTION_FOUND)
        filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        registerReceiver(mReceiver, filter)
        super.onResume()
    }

    /**
     * Start device discover with the BluetoothAdapter
     */
    private fun doDiscovery() {
        Log.d(TAG, "doDiscovery()")

        // Indicate scanning in the title
        setProgressBarIndeterminateVisibility(true)
        setTitle(R.string.scanning)

        // If we're already discovering, stop it
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED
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
        if (mBtAdapter!!.isDiscovering) {
            mBtAdapter!!.cancelDiscovery()
        }
        mPairedDevicesArrayAdapter!!.clear()
        // Request discover from BluetoothAdapter
        mBtAdapter!!.startDiscovery()
    }

    private fun returnToPreviousActivity(address: String, re_pair: Boolean, name: String) {
        if (mBtAdapter!!.isDiscovering) {
            if (ActivityCompat.checkSelfPermission(this,
                    Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED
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
            mBtAdapter!!.cancelDiscovery()
        }
        val intent = Intent()
        intent.putExtra(EXTRA_DEVICE_ADDRESS, address)
        intent.putExtra(EXTRA_RE_PAIR, re_pair)
        intent.putExtra(EXTRA_DEVICE_NAME, name)
        setResult(RESULT_OK, intent)
        finish()
    }

    private val mDeviceClickListener = OnItemClickListener { av, v, arg2, arg3 ->
        val info = (v as TextView).text.toString()
        println("message:$info")
        val address = info.substring(info.length - 17)
        val name = info.substring(0, info.length - 17)
        println("name:$name")
        returnToPreviousActivity(address, false, name)
    }
    private val mDeviceLongClickListener =
        OnItemLongClickListener { arg0, arg1, arg2, arg3 -> // if return true, don't call method onCreateContextMenu
            false
        }
    private val mCreateContextMenuListener = OnCreateContextMenuListener { menu, view, arg2 ->
        menu.setHeaderTitle(R.string.select_options)
        val info = ((arg2 as AdapterContextMenuInfo).targetView as TextView)
            .text.toString()
        println("message1:$info")
        // if(((AdapterContextMenuInfo)arg2).position < pairedDeviceNum)
        if (info.contains(" ( "
                    + resources.getText(R.string.has_paired) + " )")
        ) {
            menu.add(0, 0, 0, R.string.rePaire_connect)
                .setOnMenuItemClickListener(mOnMenuItemClickListener)
            menu.add(0, 1, 1, R.string.connect_paired)
                .setOnMenuItemClickListener(mOnMenuItemClickListener)
        } else {
            menu.add(0, 2, 2, R.string.paire_connect)
                .setOnMenuItemClickListener(mOnMenuItemClickListener)
        }
    }
    private val mOnMenuItemClickListener = MenuItem.OnMenuItemClickListener { item ->
        val info = ((item
            .menuInfo as AdapterContextMenuInfo).targetView as TextView).text.toString()
        val address = info.substring(info.length - 17)
        val name = info.substring(0, 5)
        when (item.itemId) {
            0 -> returnToPreviousActivity(address, true, name)
            1, 2 -> returnToPreviousActivity(address, false, name)
        }
        false
    }
    private val mReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val action = intent.action
            if (BluetoothDevice.ACTION_FOUND == action) {
                val device = intent
                    .getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE)
                val itemName = if (ActivityCompat.checkSelfPermission(this@BluetoothDeviceList,
                        Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
                ) return else null


                if (device != null) {
                    (device.name!!
                            + " ( "
                            + resources
                        .getText(
                            if (device.bondState == BluetoothDevice.BOND_BONDED) R.string.has_paired else R.string.not_paired) + " )"
                            + "\n" + device.address)
                }
                mPairedDevicesArrayAdapter!!.remove(itemName.toString())
                mPairedDevicesArrayAdapter!!.add(itemName.toString())
                pairedListView!!.isEnabled = true
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED
                == action
            ) {
                setProgressBarIndeterminateVisibility(false)
                setTitle(R.string.select_device)
                if (mPairedDevicesArrayAdapter!!.count == 0) {
                    val noDevices = resources.getText(
                        R.string.none_found).toString()
                    mPairedDevicesArrayAdapter!!.add(noDevices)
                    pairedListView!!.isEnabled = false
                }
                scanButton!!.isEnabled = true
            }
        }
    }

    companion object {
        private const val TAG = "DeviceListActivity"
        @JvmField
		var EXTRA_DEVICE_ADDRESS = "device_address"
        var EXTRA_RE_PAIR = "re_pair"
        var EXTRA_DEVICE_NAME = "device_name"
    }
}