package com.payswitch.momopos.ui

import android.Manifest
import android.app.AlertDialog
import android.app.Dialog
import android.bluetooth.BluetoothAdapter
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Message
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.RecyclerView
import com.payswitch.momopos.Adapter.GoodsAdapter
import com.payswitch.momopos.ActivityHomePage
import com.payswitch.momopos.R
import com.payswitch.momopos.bean.GoodBean
import com.payswitch.momopos.constants.Constants
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.*
import kotlin.collections.ArrayList

class HomeActivity : AppCompatActivity() {
    private val rvGoods: RecyclerView? = null
    private val contentValues: ContentValues? = null
    private var goodList: List<GoodBean>? = null
    private val adapter: GoodsAdapter? = null
    val list: List<GoodBean> = ArrayList()
    var cartlist: MutableList<GoodBean> = ArrayList()
    var goodMap: Map<Int, List<GoodBean>> = HashMap()
    private val tvGoodAmount: EditText? = null
    var goodAmount = 0
    private val continueBtn: Button? = null
    var bleList: ArrayList<String>? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        /*tvGoodAmount = findViewById(R.id.tvGoodAmount);
        continueBtn = findViewById(R.id.continueBtn);*/

        showAlert()

        //initView();
        //initData();
        //initListener();
        //moveTocard();

        
        val ble_adapter = BluetoothAdapter.getDefaultAdapter() ?: return
        if (!ble_adapter.isEnabled) {
            val enableBTIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            if (ActivityCompat.checkSelfPermission(
                    this,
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
            startActivity(enableBTIntent)
        }
        if (!ble_adapter.isEnabled) return
        val devices = ble_adapter.bondedDevices
        bleList = ArrayList()
        for (device in devices) bleList!!.add(device.name + "|" + device.address)
        showDialog()
    }

    private fun showDialog() {
        val view = LayoutInflater.from(this).inflate(R.layout.select_device, null, false)
        val dialog = AlertDialog.Builder(this).setView(view).create()
        val spin = view.findViewById<Spinner>(R.id.device_list)
        val btn = view.findViewById<Button>(R.id.confirm_device)
        val bleAdapter =
            ArrayAdapter(this, android.R.layout.simple_list_item_single_choice, bleList!!.toList())
        spin.adapter = bleAdapter
        btn.setOnClickListener {
            val `val` = spin.selectedItem.toString()
            val pair = `val`.split("\\|".toRegex()).toTypedArray()
            Constants.device_name = pair[0]
            Constants.device_mac = pair[1]
            dialog.dismiss()
        }
        dialog.setCanceledOnTouchOutside(false)
        dialog.setCancelable(false)
        dialog.show()
    }

    var goodBean: GoodBean? = null

    private fun initListener() {
        adapter!!.setOnCartClickListener {
            //tvGoodAmount.setVisibility(View.VISIBLE);
            //goodAmount += 1;
            //tvGoodAmount.setText(goodAmount + "");
            //goodBean = adapter.getDataList().get(position);
            //cartlist.add(goodBean);
        }
    }

    /*private void moveTocard(){
        continueBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (tvGoodAmount.getText().toString().matches("")){
                    Toast.makeText(getApplicationContext(),"Please select goods",Toast.LENGTH_SHORT).show();
                }else {
                    EventBus.getDefault().postSticky(cartlist);
                    Intent intent = new Intent(HomeActivity.this, SettlementActivity.class);
                    intent.putExtra("Amount", tvGoodAmount.getText().toString());
                    startActivity(intent);
                }
            }
        });
    }*/
    /* private void initView() {

        */
    /**/ /*setBackMenuVisibility(View.INVISIBLE);

        //setTitleText("TOP HOT LIST");
        //adapter = new GoodsAdapter(rvGoods);
        //rvGoods.setLayoutManager(new LinearLayoutManager(this));
        //rvGoods.setAdapter(adapter);
    }*/
    /* private void initData() {
        EventBus.getDefault().register(this);

        Cursor cursor = DataBaseOpenHelper.query(DataBaseOpenHelper.TABLE_NAME_GOOD, DataBaseOpenHelper.SQL_ORDER_BY_KEY_ID_ASC);
        if (cursor.getCount() == 0) {
            addNewData();
        } else {
            goodList = new ArrayList<>();
            while (cursor.moveToNext()) {
                int goodImg = cursor.getInt(1);
                String goodName = cursor.getString(2);
                String goodPrice = cursor.getString(3);
                String goodIntroduction = cursor.getString(4);
                int goodAmount = cursor.getInt(5);
                int hasSpprice = cursor.getInt(6);
                String specialPrice = cursor.getString(7);
                int type = cursor.getInt(8);
                int hasFullIntroduction = cursor.getInt(9);

                GoodBean goodBean = new GoodBean();
                goodBean.setImg(goodImg);
                goodBean.setName(goodName);
                goodBean.setPrice(goodPrice);
                goodBean.setIntrodection(goodIntroduction);
                goodBean.setAmount(goodAmount);
                goodBean.setHasSpecialPrice(hasSpprice);
                goodBean.setSpecialPrice(specialPrice);
                goodBean.setHasFullReduction(hasFullIntroduction);
                goodBean.setType(type);

                goodList.add(goodBean);
            }
        }
        adapter.setData(goodList);
    }*/
    /*private void addNewData() {

        new Thread() {
            @Override
            public void run() {
                super.run();

                GoodBean bean = new GoodBean();
                bean.setImg(R.mipmap.good_1);
                bean.setName("OClean X,Smart touch screen sonic electric toothbrush,beige");
                bean.setPrice("¥299");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥279");
                bean.setHasFullReduction(0);
                bean.setIntrodection("The world's first color touch screen electric toothbrush, blind zone detection");
                bean.setType(1);
                list.add(bean);

                */
    /*bean = new GoodBean();
                bean.setImg(R.mipmap.good_2);
                bean.setName("Straight white negative ion hair dryer upgrade");
                bean.setPrice("¥169");
                bean.setAmount(100998);
                bean.setHasSpecialPrice(0);
                bean.setSpecialPrice("");
                bean.setHasFullReduction(0);
                bean.setIntrodection("Salon-class air volume, ten million negative ions, Mabuchi Motor");
                bean.setType(2);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_3);
                bean.setName("Civic prevention and hair removal combination");
                bean.setPrice("¥69");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥59");
                bean.setHasFullReduction(0);
                bean.setIntrodection("National special certificate，Professional hair loss prevention，16 years of focus on black technology");
                bean.setType(3);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_4);
                bean.setName("WX-FT09, White");
                bean.setPrice("¥169");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥159");
                bean.setHasFullReduction(0);
                bean.setIntrodection("Negative ion hair care，third gear hot and cold，telescopic comb");
                bean.setType(4);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_5);
                bean.setName("Water muscle beauty skin care combination, three-piece");
                bean.setPrice("¥249");
                bean.setAmount(100099);
                bean.setHasSpecialPrice(0);
                bean.setSpecialPrice("");
                bean.setHasFullReduction(1);
                bean.setIntrodection("Classic skin care three-piece，skin care essential，peace of mind，elegant gift box");
                bean.setType(5);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_6);
                bean.setName("Fei color resistant LED ballet mirror");
                bean.setPrice("¥399");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥359");
                bean.setHasFullReduction(1);
                bean.setIntrodection("Rotating light control，wave to light，three-stop light source,long battery life");
                bean.setType(6);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_7);
                bean.setName("DEZONE Soft silk satin matte lip glaze case");
                bean.setPrice("¥69");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥59");
                bean.setHasFullReduction(0);
                bean.setIntrodection("Courtesy selection, luxury love");
                bean.setType(7);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_8);
                bean.setName("Water Muscle Beauty Makeup Powder (with a makeup brush)");
                bean.setPrice("¥79");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(0);
                bean.setSpecialPrice("");
                bean.setHasFullReduction(1);
                bean.setIntrodection("Make-up oil control, light makeup, five-color repair capacit");
                bean.setType(8);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_9);
                bean.setName("Four-head reciprocating razor");
                bean.setPrice("¥299");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥289");
                bean.setHasFullReduction(1);
                bean.setIntrodection("Deep deep shaving, body wash, long battery life, TYPE-C charging port");
                bean.setType(9);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_10);
                bean.setName("Dr. Bay 0+ Whitening Toothpaste");
                bean.setPrice("¥18");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥17");
                bean.setHasFullReduction(0);
                bean.setIntrodection("Safety formula / scientific brightening / strong cleaning / long-lasting awake");
                bean.setType(10);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_11);
                bean.setName("AMIRO O series small black mirror makeup mirror charging board");
                bean.setPrice("¥599");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(1);
                bean.setSpecialPrice("¥569");
                bean.setHasFullReduction(0);
                bean.setIntrodection("Make-up color reproduction, highlight does not hurt the eyes, intelligent lighting is extinguished");
                bean.setType(11);
                list.add(bean);

                bean = new GoodBean();
                bean.setImg(R.mipmap.good_12);
                bean.setName("DOCO Intelligent Acoustic Cleansing Instrument");
                bean.setPrice("¥239");
                bean.setAmount(100000);
                bean.setHasSpecialPrice(0);
                bean.setSpecialPrice("");
                bean.setHasFullReduction(1);
                bean.setIntrodection("iF Germany Award Double Power Efficient");
                bean.setType(12);
                list.add(bean);
                handler.sendEmptyMessage(0);*/
    /*
                for (GoodBean goodBean : list) {
                    contentValues = new ContentValues();
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_IMG, goodBean.getImg());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_NAME, goodBean.getName());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_PRICE, goodBean.getPrice());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_AMOUNT, goodBean.getAmount());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_HAS_SPECIAL_PRICE, goodBean.getHasSpecialPrice());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_SPECIAL_PRICE, goodBean.getSpecialPrice());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_HAS_FULL_REDUCTION, goodBean.getHasFullReduction());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_INTRODUCTION, goodBean.getIntrodection());
                    contentValues.put(DataBaseOpenHelper.KEY_GOOD_TYPE, goodBean.getType());

                    DataBaseOpenHelper.insert(DataBaseOpenHelper.TABLE_NAME_GOOD, contentValues);
                }

            }
        }.start();
    }*/

    var handler: Handler = object : Handler() {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            when (msg.what) {
                0 -> {
                    goodList = list
                    adapter!!.setData(goodList)
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onTransactionFinished(code: String) {
        if (code == "0") {
            goodAmount = 0
            cartlist.clear()
            tvGoodAmount!!.setText("")
            tvGoodAmount.visibility = View.GONE
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        supportActionBar!!.show()
        supportActionBar!!.title = "Card Payment"
        //supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home -> {
                val intent = Intent(this, ActivityHomePage::class.java)
                startActivity(intent)
            }
        }
        return super.onOptionsItemSelected(item)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        val intent = Intent(this@HomeActivity, ActivityHomePage::class.java)
        startActivity(intent)
        super.onBackPressed()
    }

    fun showAlert(){
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.activity_toast_input_card_amount)
        dialog.setCancelable(false)
        val value = dialog.findViewById<TextView>(R.id.tvGoodAmount)
        dialog.findViewById<View>(R.id.continueBtn).setOnClickListener {
            when{
                value.text.toString() == "" -> {
                    Toast.makeText(this, "Field must not be empty", Toast.LENGTH_LONG).show()
                }
                else ->{
                    val intent = Intent(this@HomeActivity, SettlementActivity::class.java)
                    intent.putExtra("Amount", value.text.toString())
                    startActivity(intent)
                    dialog.dismiss()
                }
            }
        }
        dialog.findViewById<View>(R.id.cancelBtn).setOnClickListener {
            val intent = Intent(this, ActivityHomePage::class.java)
            startActivity(intent)
        }
        dialog.show()
    }
}