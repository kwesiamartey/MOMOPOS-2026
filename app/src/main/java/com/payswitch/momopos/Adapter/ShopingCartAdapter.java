package com.payswitch.momopos.Adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;


import com.payswitch.momopos.R;
import com.payswitch.momopos.bean.GoodBean;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.List;

public class ShopingCartAdapter extends RecyclerView.Adapter<ShopingCartAdapter.ViewHolder> {
    private Context mContext;
    private List<GoodBean> dataList = new ArrayList<>();
    private View view;
    private DateFormat dateFormat;

    public ShopingCartAdapter(RecyclerView recyclerView) {
        this.mContext = recyclerView.getContext();
    }

    public void setData(List<GoodBean> dataList) {
        if (null != dataList) {
            this.dataList.clear();
            this.dataList.addAll(dataList);
//            notifyDataSetChanged();
        }
    }

    public List<GoodBean> getDataList(){
        return dataList;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private ImageView imgHead;
        private TextView tvName;
        private TextView tvIntroduction;
        private TextView tvSPrice;
        private TextView tvFullReduction;
        private TextView tvSpecialPrice;
        private TextView tvPrice;
        private ImageView imgCart;
        private ConstraintLayout cl;
        private TextView tvGoodCount;

        private ViewHolder(View itemView) {
            super(itemView);
            imgHead = itemView.findViewById(R.id.imgGoodHead);
            tvName = itemView.findViewById(R.id.tvGoodName);
            tvIntroduction = itemView.findViewById(R.id.tvIntroduction);
            tvSPrice = itemView.findViewById(R.id.tvSPrice);
            tvFullReduction = itemView.findViewById(R.id.tvFullReduction);
            tvSpecialPrice = itemView.findViewById(R.id.tvSpecialPrice);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            imgCart = itemView.findViewById(R.id.imgCart);
            cl = itemView.findViewById(R.id.cl);
            tvGoodCount = itemView.findViewById(R.id.tvGoodCount);
        }
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        view = LayoutInflater.from(mContext).inflate(R.layout.item_good, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, final int position) {
        holder.imgCart.setVisibility(View.GONE);
        holder.imgHead.setImageResource(dataList.get(position).getImg());
        holder.tvName.setText(dataList.get(position).getName());
        holder.tvIntroduction.setText(dataList.get(position).getIntrodection());
        holder.tvGoodCount.setVisibility(View.VISIBLE);
        holder.tvGoodCount.setText("Quantity: " + dataList.get(position).getSelectCount());
        if (dataList.get(position).getHasSpecialPrice() == 0){
            holder.tvSPrice.setVisibility(View.GONE);
            holder.tvPrice.setVisibility(View.GONE);
            holder.tvSpecialPrice.setText(dataList.get(position).getPrice());
        }else if (dataList.get(position).getHasSpecialPrice() == 1){
            holder.tvSPrice.setVisibility(View.VISIBLE);
            holder.tvPrice.setVisibility(View.VISIBLE);
            holder.tvPrice.getPaint().setFlags(Paint. STRIKE_THRU_TEXT_FLAG);
            holder.tvSpecialPrice.setText(dataList.get(position).getSpecialPrice());
            holder.tvPrice.setText(dataList.get(position).getPrice());
        }

        if (dataList.get(position).getHasFullReduction() == 0){
            holder.tvFullReduction.setVisibility(View.GONE);
        }else if (dataList.get(position).getHasFullReduction() == 1){
            holder.tvFullReduction.setVisibility(View.VISIBLE);
        }

        if (holder.tvSPrice.getVisibility() == View.GONE && holder.tvFullReduction.getVisibility() == View.GONE){
            holder.cl.setVisibility(View.GONE);
        }

        holder.imgCart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onCartClickListener.onCartClicked(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public interface IOnCartClickListener{
        void onCartClicked(int position);
    }

    private IOnCartClickListener onCartClickListener;
    public void setOnCartClickListener(IOnCartClickListener onCartClickListener){
        this.onCartClickListener = onCartClickListener;
    }
}
