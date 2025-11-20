package com.payswitch.momopos.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.payswitch.momopos.Adapter.ShopingCartAdapter;
import com.payswitch.momopos.R;
import com.payswitch.momopos.base.BaseActivity;
import com.payswitch.momopos.bean.GoodBean;
import com.payswitch.momopos.constants.Constants;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCartActivity extends BaseActivity {

    private RecyclerView rvShoppingCart;
    private ShopingCartAdapter adapter;
    private List<GoodBean> selectedGoodList;
    private TextView tvGoodAmount;
    private TextView tvGoodsQuantity;
    private TextView tvSettlement;
    int goodQuantity = 0;
    int totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initView();
        EventBus.getDefault().register(this);
        initListener();
    }

    private void initListener() {
        tvSettlement.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Constants.totalAmount = getIntent().getStringExtra("Amount");
                Intent intent = new Intent(ShoppingCartActivity.this, SettlementActivity.class);
                intent.putExtra("Amount", Constants.totalAmount);
                startActivity(intent);
            }
        });
    }

    private void initView() {
        setContentLayout(R.layout.activity_shopping_carts, this);
        setTitleText("Shopping Cart");
        rvShoppingCart = findViewById(R.id.rvShoppingCart);
        tvGoodAmount = findViewById(R.id.tvTotalAmount);
        tvGoodsQuantity = findViewById(R.id.tvGoodsQuantity);
        tvSettlement = findViewById(R.id.tvSettlement);
        adapter = new ShopingCartAdapter(rvShoppingCart);
        rvShoppingCart.setLayoutManager(new LinearLayoutManager(this));
        rvShoppingCart.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    public void getGoodList(List<GoodBean> list) {
        selectedGoodList = new ArrayList<>();

        GoodBean beanType1 = null;
        GoodBean beanType2 = null;
        GoodBean beanType3 = null;
        GoodBean beanType4 = null;
        GoodBean beanType5 = null;
        GoodBean beanType6 = null;
        GoodBean beanType7 = null;
        GoodBean beanType8 = null;
        GoodBean beanType9 = null;
        GoodBean beanType10 = null;
        GoodBean beanType11 = null;
        GoodBean beanType12 = null;

        int type1Count = 0;
        int type2Count = 0;
        int type3Count = 0;
        int type4Count = 0;
        int type5Count = 0;
        int type6Count = 0;
        int type7Count = 0;
        int type8Count = 0;
        int type9Count = 0;
        int type10Count = 0;
        int type11Count = 0;
        int type12Count = 0;


        for (GoodBean goodBean : list) {
            switch (goodBean.getType()) {
                case 1:
                    if (beanType1 == null) {
                        beanType1 = goodBean;
                    }
                    type1Count += 1;
                    beanType1.setSelectCount(type1Count);
                    break;
                case 2:
                    if (beanType2 == null) {
                        beanType2 = goodBean;
                    }
                    type2Count += 1;
                    beanType2.setSelectCount(type2Count);
                    break;
                case 3:
                    if (beanType3 == null) {
                        beanType3 = goodBean;
                    }
                    type3Count += 1;
                    beanType3.setSelectCount(type3Count);
                    break;
                case 4:
                    if (beanType4 == null) {
                        beanType4 = goodBean;
                    }
                    type4Count += 1;
                    beanType4.setSelectCount(type4Count);
                    break;
                case 5:
                    if (beanType5 == null) {
                        beanType5 = goodBean;
                    }
                    type5Count += 1;
                    beanType5.setSelectCount(type5Count);
                    break;
                case 6:
                    if (beanType6 == null) {
                        beanType6 = goodBean;
                    }
                    type6Count += 1;
                    beanType6.setSelectCount(type6Count);
                    break;
                case 7:
                    if (beanType7 == null) {
                        beanType7 = goodBean;
                    }
                    type7Count += 1;
                    beanType7.setSelectCount(type7Count);
                    break;
                case 8:
                    if (beanType8 == null) {
                        beanType8 = goodBean;
                    }
                    type8Count += 1;
                    beanType8.setSelectCount(type8Count);
                    break;
                case 9:
                    if (beanType9 == null) {
                        beanType9 = goodBean;
                    }
                    type9Count += 1;
                    beanType9.setSelectCount(type9Count);
                    break;
                case 10:
                    if (beanType10 == null) {
                        beanType10 = goodBean;
                    }
                    type10Count += 1;
                    beanType10.setSelectCount(type10Count);
                    break;
                case 11:
                    if (beanType11 == null) {
                        beanType11 = goodBean;
                    }
                    type11Count += 1;
                    beanType11.setSelectCount(type11Count);
                    break;
                case 12:
                    if (beanType12 == null) {
                        beanType12 = goodBean;
                    }
                    type12Count += 1;
                    beanType12.setSelectCount(type12Count);
                    break;
            }
        }

        if (beanType1 != null) {
            selectedGoodList.add(beanType1);
        }

        if (beanType2 != null) {
            selectedGoodList.add(beanType2);
        }

        if (beanType3 != null) {
            selectedGoodList.add(beanType3);
        }

        if (beanType4 != null) {
            selectedGoodList.add(beanType4);
        }

        if (beanType5 != null) {
            selectedGoodList.add(beanType5);
        }

        if (beanType6 != null) {
            selectedGoodList.add(beanType6);
        }

        if (beanType7 != null) {
            selectedGoodList.add(beanType7);
        }

        if (beanType8 != null) {
            selectedGoodList.add(beanType8);
        }

        if (beanType9 != null) {
            selectedGoodList.add(beanType9);
        }

        if (beanType10 != null) {
            selectedGoodList.add(beanType10);
        }

        if (beanType11 != null) {
            selectedGoodList.add(beanType11);
        }

        if (beanType12 != null) {
            selectedGoodList.add(beanType12);
        }
        adapter.setData(selectedGoodList);

        for (GoodBean goodBean : selectedGoodList) {
            if (goodBean.getHasSpecialPrice() == 0) {
                totalAmount += Integer.parseInt(goodBean.getPrice().substring(1)) * goodBean.getSelectCount();
            } else if (goodBean.getHasSpecialPrice() == 1) {
                totalAmount += Integer.parseInt(goodBean.getSpecialPrice().substring(1)) * goodBean.getSelectCount();
            }

            goodQuantity += goodBean.getSelectCount();
        }

        tvGoodAmount.setText("¥" + totalAmount);
        tvGoodsQuantity.setText(goodQuantity + "");
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onTransactionFinished(String code) {
        if (code.equals("0")) {
            finish();
        }
    }
}
